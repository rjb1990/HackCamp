# Application Architecture (Current)

This replaces the older JPG diagrams, which no longer reflect the current design. It is generated from the code on `main` as of 8 December 2026. These diagrams render automatically on GitHub; update this file when the structure changes so it stays the single source of truth.

## 1. High-level overview

How a message moves through the system, end to end.

```mermaid
flowchart LR
    subgraph Clients
        UI[Dashboard UI<br/>index.html + Bootstrap]
        API[External API callers]
        FEED[Data Feeder<br/>synthetic messages]
    end

    subgraph Broker["Spring Boot Broker Application"]
        CTRL[Controllers<br/>REST + Thymeleaf]
        SVC[Services<br/>validation, routing, delivery, audit]
        REPO[Repositories<br/>JdbcTemplate SQL]
    end

    DB[("SQLite database<br/>messages, exceptions,<br/>routing_rules, audit_log")]
    DEST[Simulated destinations<br/>Inventory / Supplier / Orders / Warehouse]

    UI --> CTRL
    API --> CTRL
    FEED --> SVC
    CTRL --> SVC
    SVC --> REPO
    REPO --> DB
    SVC --> DEST
```

## 2. Module map

Every current class and what depends on what. `DeprecatedAssets` is intentionally excluded — nothing should depend on it.

```mermaid
flowchart TB
    subgraph controller["controller (HTTP layer)"]
        MC[MessageController<br/>/api/messages]
        FC[FeederController<br/>/api/feeder]
        EC[ExceptionController<br/>/api/exceptions]
        RC[RuleController<br/>/api/rules]
        SC[StatsController<br/>/api/stats]
        DC[DashboardController<br/>/ dashboard page]
        AEH[ApiExceptionHandler<br/>error responses]
    end

    subgraph service["service (business logic)"]
        MBS[MessageBrokerService<br/>core processing flow]
        DFS[DataFeederService<br/>scheduled generator]
        VS[ValidationService]
        RE[RuleEngine]
        ES[EndpointService<br/>simulated delivery]
        AS[AuditService]
        SS[StatsService]
    end

    subgraph repository["repository (persistence)"]
        MR[MessageRepository]
        ER[ExceptionRepository]
        RR[RuleRepository]
        AR[AuditRepository]
    end

    subgraph config["config (startup)"]
        DBC[DatabaseConfig<br/>SQLite PRAGMAs + seed rules]
        MET[MetricsConfig]
    end

    DB[("SQLite database")]

    MC --> MBS
    MC --> MR
    MC --> AS
    FC --> DFS
    EC --> MBS
    EC --> ER
    EC --> AS
    RC --> RR
    SC --> SS

    DFS --> MBS
    MBS --> MR
    MBS --> ER
    MBS --> VS
    MBS --> RE
    MBS --> ES
    MBS --> AS
    RE --> RR
    AS --> AR
    SS --> MR
    SS --> ER
    SS --> DFS

    MR --> DB
    ER --> DB
    RR --> DB
    AR --> DB
    DBC --> DB
```

The `model` package (records such as `InboundMessage`, `MessageRecord`, `ProcessingResult`, `RoutingRule`, `ExceptionRecord`, `AuditRecord`, `DashboardStats`, `FeederConfig`, `ApiError`, plus the `MessageStatus` and `ExceptionStatus` enums) is shared by all three layers and is not drawn above to keep the diagram readable.

## 3. Message processing flow

What `MessageBrokerService.process` does with each incoming message.

```mermaid
flowchart TB
    IN[Message arrives<br/>POST /api/messages or feeder tick] --> DUP{Duplicate<br/>message ID?}
    DUP -- yes --> C409[409 Conflict]
    DUP -- no --> PERSIST[Insert into messages table<br/>status RECEIVED + audit]
    PERSIST --> VAL{ValidationService<br/>valid?}
    VAL -- no --> EXC[Mark EXCEPTION<br/>create exception record + audit]
    VAL -- yes --> ROUTE{RuleEngine finds<br/>enabled routing rule?}
    ROUTE -- no --> EXC
    ROUTE -- yes --> DELIVER{EndpointService<br/>delivery succeeds?}
    DELIVER -- no --> EXC
    DELIVER -- yes --> DONE[Mark DELIVERED<br/>record destination + audit]
    EXC --> RETRY[Operator retry or reject<br/>via /api/exceptions]
    RETRY -. corrected payload .-> VAL
```

## 4. Known gaps (work in progress)

The diagram shows the intended wiring. The following are not finished yet and are assigned to the team:

- Several repository and service methods are header-only stubs awaiting implementation.
- `MessageRepository.insert` and `MessageBrokerService` currently disagree on the insert arguments.
- The datasource is not yet wired to the pre-existing database source (to be confirmed and provided).
- `pom.xml` has a duplicate `jackson-databind` dependency blocking the build.
