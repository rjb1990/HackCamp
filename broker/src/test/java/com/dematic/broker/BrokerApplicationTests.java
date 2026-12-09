package com.dematic.broker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration coverage for the message broker's REST API, database-backed
 * workflows, Prometheus metrics, and overview page.
 *
 * <p>The tests boot the real Spring application and use MockMvc to issue
 * requests without opening a network port. A dedicated SQLite database keeps
 * test records separate from data created by a normal local application run.</p>
 */
@SpringBootTest(properties = {
        // Keep integration-test records separate from the normal local database.
        "spring.datasource.url=jdbc:sqlite:data/test-broker.db",
        // The dashboard embeds this configured URL; a running Grafana instance is unnecessary.
        "broker.grafana.url=http://127.0.0.1:3000"
})
@AutoConfigureMockMvc
@AutoConfigureMetrics
class BrokerApplicationTests {
    /** Sends simulated HTTP requests through the configured Spring MVC application. */
    @Autowired private MockMvc mockMvc;

    /** Provides direct database access for deterministic setup and persistence checks. */
    @Autowired private JdbcTemplate jdbc;

    /** Parses API response bodies when a test needs an identifier returned in JSON. */
    @Autowired private ObjectMapper objectMapper;

    /**
     * Restores a predictable database baseline before each test.
     *
     * <p>Audit entries and exceptions reference messages, so dependent rows are
     * cleared first. Routing rules are deduplicated and reset to the standard
     * enabled destinations and priority so mutations cannot leak between tests.</p>
     */
    @BeforeEach
    void clearDatabase() {
        // Clear child records before messages to satisfy the foreign-key constraints.
        jdbc.update("DELETE FROM audit_log");
        jdbc.update("DELETE FROM exceptions");
        jdbc.update("DELETE FROM messages");

        // Keep one seeded rule per message type so rule lookups remain deterministic.
        jdbc.update("DELETE FROM routing_rules WHERE id NOT IN " +
                "(SELECT MIN(id) FROM routing_rules GROUP BY message_type)");

        // Restore the default rule state after tests that change or add routing rules.
        jdbc.update("UPDATE routing_rules SET enabled = 1, priority = 10, destination = CASE message_type " +
                "WHEN 'INVENTORY_UPDATE' THEN 'Inventory' WHEN 'SUPPLIER_UPDATE' THEN 'Supplier' " +
                "WHEN 'PURCHASE_ORDER' THEN 'Orders' ELSE 'Warehouse' END");
    }

    /**
     * Checks that each supported warehouse message shape passes validation and
     * is delivered. Inputs cover inventory, supplier, purchase-order, and
     * stock-movement messages.
     */
    @ParameterizedTest
    @ValueSource(strings = {
            // Inventory messages require an SKU, quantity, and location.
            "{\"messageId\":\"inventory-1\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"sku\":\"SKU-1\",\"quantity\":12,\"location\":\"ZONE-A\"}}",
            // Supplier messages carry supplier identification and display information.
            "{\"messageId\":\"supplier-1\",\"type\":\"SUPPLIER_UPDATE\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"supplierId\":\"SUP-1\",\"supplierName\":\"Northstar\"}}",
            // Purchase orders include order and supplier IDs plus a line-item array.
            "{\"messageId\":\"order-1\",\"type\":\"PURCHASE_ORDER\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"orderId\":\"PO-1\",\"supplierId\":\"SUP-1\",\"items\":[{\"sku\":\"SKU-1\",\"quantity\":2}]}}",
            // Stock movements describe the item and both ends of the movement.
            "{\"messageId\":\"movement-1\",\"type\":\"STOCK_MOVEMENT\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"sku\":\"SKU-1\",\"quantity\":2,\"fromLocation\":\"ZONE-A\",\"toLocation\":\"ZONE-B\"}}"
    })
    void validWarehouseMessagesAreDelivered(String message) throws Exception {
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content(message))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
    }

    /**
     * Checks that invalid quantities, missing required fields, and unsupported
     * message types are recorded as open exceptions rather than delivered.
     */
    @Test
    void invalidAndUnknownMessagesBecomeExceptions() throws Exception {
        // A negative inventory quantity fails the domain rule but is still recorded as a submitted message.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("bad-quantity", -1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")))
                .andExpect(jsonPath("$.reason").value("quantity must be a non-negative number"));

        // The JSON is valid, but the inventory payload omits the required SKU.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageId\":\"missing-1\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"TEST\",\"payload\":{\"quantity\":2}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")))
                .andExpect(jsonPath("$.reason").value("sku is required"));

        // This type has no supported validation/routing rule.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageId\":\"unknown-1\",\"type\":\"SOMETHING_ELSE\",\"source\":\"TEST\",\"payload\":{}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")));

        // Verify all three failures were added to the open queue.
        mockMvc.perform(get("/api/exceptions?status=OPEN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()", is(3)));
    }

    /**
     * Checks the malformed-JSON error path: the request is represented as an
     * exception and included in the aggregate statistics.
     */
    @Test
    void malformedJsonIsRecordedAndReportedAsAnException() throws Exception {
        // Deliberately submit incomplete JSON to exercise request-parsing error handling.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content("{\"type\":"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status", is("EXCEPTION")));
        // The malformed request should still be reflected in persisted exception statistics.
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exceptions", is(1)));
    }

    /**
     * Checks that a correction can resolve an exception without replacing the
     * original stored payload, and that retrying an already-resolved exception
     * is rejected.
     */
    @Test
    void correctionRetryResolvesExceptionWithoutOverwritingOriginalPayload() throws Exception {
        // Retain the exact first payload so the stored record can be checked after resolution.
        String originalPayload = "{\"sku\":\"SKU-1\",\"quantity\":-8,\"location\":\"ZONE-A\"}";
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageId\":\"retry-1\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"WAREHOUSE_01\",\"payload\":" + originalPayload + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")));

        // The API-generated ID is needed to address the specific exception's retry endpoint.
        JsonNode exceptionList = objectMapper.readTree(mockMvc.perform(get("/api/exceptions?status=OPEN"))
                .andReturn().getResponse().getContentAsString());
        long exceptionId = exceptionList.path("items").get(0).path("id").asLong();
        // Supply a valid replacement message inside the correction request wrapper.
        String corrected = "{\"message\":{\"messageId\":\"retry-1\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"sku\":\"SKU-1\",\"quantity\":8,\"location\":\"ZONE-A\"}}}";
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/retry")
                        .contentType(MediaType.APPLICATION_JSON).content(corrected))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
        // Check the final delivery status while ensuring the original payload remains auditable.
        mockMvc.perform(get("/api/messages/retry-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message.status", is("DELIVERED")))
                .andExpect(jsonPath("$.message.payload").value(originalPayload));
        // Once resolved, the same exception must not be processed again.
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/retry")
                        .contentType(MediaType.APPLICATION_JSON).content(corrected))
                .andExpect(status().isConflict());
    }

    /**
     * Checks that message IDs are unique and duplicate submissions do not
     * inflate the persisted-message totals returned by the stats endpoint.
     */
    @Test
    void duplicateIdsAreRejectedAndDashboardUsesPersistedValues() throws Exception {
        String message = inventoryMessage("duplicate-1", 5);
        // First submission stores and delivers the message.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content(message))
                .andExpect(status().isCreated());
        // Reusing the primary message ID is rejected as a conflict.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content(message))
                .andExpect(status().isConflict());
        // The duplicate must not increment either the total or delivered count.
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.delivered", is(1)));
    }

    /**
     * Checks that disabling the matching routing rule prevents delivery and
     * places an otherwise valid message into the exception queue.
     */
    @Test
    void disabledRuleRoutesMessageToExceptionQueue() throws Exception {
        // Look up the seeded rule because the API updates rules by their database-generated IDs.
        long ruleId = jdbc.queryForObject("SELECT id FROM routing_rules WHERE message_type = 'INVENTORY_UPDATE'", Long.class);
        mockMvc.perform(put("/api/rules/" + ruleId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"priority\":10,\"enabled\":false,\"destination\":\"Inventory\"}"))
                .andExpect(status().isOk());
        // With the only matching rule disabled, this otherwise valid message cannot be delivered.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("disabled-rule-1", 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")));
    }

    /**
     * Checks that the highest-priority enabled rule selects the destination and
     * that a simulated downstream delivery failure creates an exception.
     */
    @Test
    void highestPriorityRuleWinsAndEndpointFailuresBecomeExceptions() throws Exception {
        // Create a second enabled rule for the same type with a higher priority and different destination.
        jdbc.update("INSERT INTO routing_rules (name, message_type, destination, priority, enabled) VALUES (?, ?, ?, ?, 1)",
                "Inventory override", "INVENTORY_UPDATE", "Orders", 99);
        // The highest-priority rule should determine the selected destination.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("priority-1", 3)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destination", is("Orders")));

        // This internal test flag simulates an error returned by the delivery endpoint.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageId\":\"endpoint-fail-1\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"TEST\",\"payload\":{\"sku\":\"SKU-1\",\"quantity\":2,\"location\":\"ZONE-A\",\"_simulateEndpointFailure\":true}}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")))
                .andExpect(jsonPath("$.reason").value(org.hamcrest.Matchers.containsString("Simulated delivery failed")));
    }

    /**
     * Checks that AI analysis is unavailable with the default configuration
     * while manual rejection of an open exception remains available.
     */
    @Test
    void exceptionCanBeRejectedAndAiIsDisabledByDefault() throws Exception {
        // Create an open exception from a message that fails quantity validation.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("reject-1", -1)))
                .andExpect(status().isCreated());
        // Resolve the generated ID from the exception listing for subsequent actions.
        JsonNode exceptionList = objectMapper.readTree(mockMvc.perform(get("/api/exceptions?status=OPEN"))
                .andReturn().getResponse().getContentAsString());
        long exceptionId = exceptionList.path("items").get(0).path("id").asLong();
        // Analysis should be unavailable because inference is disabled by default.
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/analyse"))
                .andExpect(status().isServiceUnavailable());
        // Manual operator rejection remains available without AI.
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/reject"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("REJECTED")));
    }

    /**
     * Checks that a held message can be retried from its stored original
     * payload after its route is re-enabled, without a correction request body.
     */
    @Test
    void originalMessageCanBeRetriedWithoutSendingACorrectionBody() throws Exception {
        // Disable the route so routing, not payload validation, creates the exception.
        long ruleId = jdbc.queryForObject("SELECT id FROM routing_rules WHERE message_type = 'INVENTORY_UPDATE'", Long.class);
        jdbc.update("UPDATE routing_rules SET enabled = 0 WHERE id = ?", ruleId);
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("original-retry-1", 6)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("EXCEPTION")));
        // Find the queued exception, then restore its route so a retry can succeed.
        JsonNode exceptionList = objectMapper.readTree(mockMvc.perform(get("/api/exceptions?status=OPEN"))
                .andReturn().getResponse().getContentAsString());
        long exceptionId = exceptionList.path("items").get(0).path("id").asLong();
        jdbc.update("UPDATE routing_rules SET enabled = 1 WHERE id = ?", ruleId);
        // Omitting a body exercises retry using the stored original message content.
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/retry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));
    }

    /**
     * Checks the feeder's start and stop controls and verifies that a batch
     * request returns the requested number of generated messages.
     */
    @Test
    void feederCanStartStopAndGenerate() throws Exception {
        // Starting and stopping exercise the feeder's state-control endpoints.
        mockMvc.perform(post("/api/feeder/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.running", is(true)));
        mockMvc.perform(post("/api/feeder/stop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.running", is(false)));
        // A one-shot batch request should return exactly the requested count.
        mockMvc.perform(post("/api/feeder/batch").contentType(MediaType.APPLICATION_JSON).content("{\"count\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(3)));
    }

    /**
     * Checks Prometheus counters and open-exception gauges before and after a
     * retry resolves an exception. Also ensures raw caller-supplied message
     * types are not exposed as metric labels.
     */
    @Test
    void prometheusMetricsReflectPersistedDeliveriesAndOpenExceptions() throws Exception {
        // Record one delivery to establish the delivered baseline.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("metric-delivered", 5)))
                .andExpect(status().isCreated());
        // Record a validation exception and an unknown-type exception.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(inventoryMessage("metric-invalid", -1)))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"messageId\":\"metric-unknown\",\"type\":\"private value is required\",\"source\":\"TEST\",\"payload\":{}}"))
                .andExpect(status().isCreated());
        // Add malformed input as a fourth received request and a third exception category.
        mockMvc.perform(post("/api/messages").contentType(MediaType.APPLICATION_JSON).content("{\"type\":"))
                .andExpect(status().isAccepted());

        // Read the first scrape and check received/delivered totals and exception reason gauges.
        String scrape = mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(scrape, containsString("broker_messages_received_total 4.0"));
        assertThat(scrape, containsString("broker_messages_delivered_total 1.0"));
        assertThat(scrape, containsString("broker_messages_delivered_by_destination_total{destination=\"Inventory\"} 1.0"));
        assertThat(scrape, containsString("broker_exceptions_open{reason=\"Invalid quantity\"} 1.0"));
        assertThat(scrape, containsString("broker_exceptions_open{reason=\"Unknown message type\"} 1.0"));
        assertThat(scrape, containsString("broker_exceptions_open{reason=\"Malformed JSON\"} 1.0"));
        // Raw caller-controlled type text must not be included in exported metric labels.
        assertThat(scrape, not(containsString("private value is required")));

        // Retry only the invalid-quantity exception with a valid quantity.
        long exceptionId = jdbc.queryForObject(
                "SELECT id FROM exceptions WHERE message_id = ?", Long.class, "metric-invalid");
        mockMvc.perform(post("/api/exceptions/" + exceptionId + "/retry")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":" + inventoryMessage("metric-invalid", 2) + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DELIVERED")));

        // The retry adds a delivery and closes one exception; it does not add a new received message.
        scrape = mockMvc.perform(get("/actuator/prometheus"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(scrape, containsString("broker_messages_received_total 4.0"));
        assertThat(scrape, containsString("broker_messages_delivered_total 2.0"));
        assertThat(scrape, containsString("broker_exceptions_open{reason=\"Invalid quantity\"} 0.0"));
    }

    /**
     * Checks that the overview page includes all embedded Grafana panel markers
     * and uses the configured Grafana URL instead of the removed Chart.js asset.
     */
    @Test
    void overviewContainsEmbeddedGrafanaPanelsInsteadOfChartJs() throws Exception {
        // Fetch the rendered page using the application's welcome-page route.
        String page = mockMvc.perform(get("/"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        // Verify each expected Grafana panel and the configured base URL are present in the markup.
        assertThat(page, containsString("data-grafana-panel=\"1\""));
        assertThat(page, containsString("data-grafana-panel=\"2\""));
        assertThat(page, containsString("data-grafana-panel=\"3\""));
        assertThat(page, containsString("data-grafana-url=\"http://127.0.0.1:3000\""));
        // The old Chart.js library should no longer be referenced by the overview page.
        assertThat(page, not(containsString("chart.umd.js")));
    }

    /**
     * Builds a valid inventory-message JSON body for tests that vary only the
     * message ID or quantity.
     *
     * @param id unique ID to assign to the message
     * @param quantity inventory quantity; negative values are useful for validation tests
     * @return JSON request body for {@code POST /api/messages}
     */
    private String inventoryMessage(String id, int quantity) {
        return "{\"messageId\":\"" + id + "\",\"type\":\"INVENTORY_UPDATE\",\"source\":\"WAREHOUSE_01\",\"payload\":{\"sku\":\"SKU-1\",\"quantity\":" + quantity + ",\"location\":\"ZONE-A\"}}";
    }
}
