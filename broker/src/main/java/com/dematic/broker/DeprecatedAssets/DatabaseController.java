// package com.dematic.broker.DeprecatedAssets;

// import java.io.IOException;
// import java.io.InputStream;
// // JDBC: Java's built-in way of talking to any SQL database
// import java.sql.Connection;
// import java.sql.DriverManager;
// import java.sql.PreparedStatement;
// import java.sql.ResultSet;
// import java.sql.SQLException;
// import java.sql.Statement;
// import java.time.format.DateTimeFormatter;


// // Jackson: the library that turns JSON text into Java objects
// import tools.jackson.databind.JsonNode;
// import tools.jackson.databind.ObjectMapper;

// /**
//  * Fills the Messages table with the sample messages from data/messages.json.
//  *
//  * <pre>messages.json  -->  Message objects  -->  rows in the Messages table</pre>
//  */
// public class DatabaseController {

//     // "jdbc" (the Java API) : "sqlite" (the kind of database) : the path to the file.
//     // The path starts from the folder the program runs in, so run this from HackCamp, not broker.
//     private static final String DATABASE_URL = "jdbc:sqlite:Database/dematic.db";

//     // Matches the date format the Messages table uses, e.g. 2026-01-31T09:30:00
//     private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

//     // One entry in messages.json. The names must match the names used in the file.
//     private record Sample(String type, JsonNode payload) {}

//     /** Run this to populate the database. */
//     public static void main(String[] args) throws IOException, SQLException {
//         int added = new DatabaseController().populateMessages();
//         System.out.println("Messages added: " + added);
//     }

//     /** STEP 1: opens the connection. DriverManager uses the address to find the SQLite driver. */
//     private Connection connect() throws SQLException {
//         return DriverManager.getConnection(DATABASE_URL);
//     }

//     /** STEP 2: stores one Message as one row. Each getter supplies the value for one column. */
//     private void saveMessage(Connection connection, Message message) throws SQLException {
//         // Each ? is a gap filled in below. Never join values into the SQL with +,
//         // because a value containing SQL could then change the command (SQL injection).
//         String sql = "INSERT INTO Messages (id, type, payload, status, receivedAt) VALUES (?, ?, ?, ?, ?)";

//         try (PreparedStatement statement = connection.prepareStatement(sql)) {
//             // Gaps are numbered from 1, not 0. SQLite has no UUID, enum or date type,
//             // so those values are stored as text.
//             statement.setString(1, message.getId().toString());
//             statement.setString(2, message.getType());
//             statement.setString(3, message.getPayload());
//             statement.setString(4, message.getStatus().name());
//             statement.setString(5, message.getRecievedAt().format(DATE_FORMAT));
//             statement.executeUpdate(); // The INSERT runs here
//         }
//     }

//     /** STEP 3: reads messages.json and creates one Message for each entry. */
//     private Message[] loadMessages() throws IOException {
//         // The first "/" means "start from the top of src/main/resources"
//         try (InputStream file = DatabaseController.class.getResourceAsStream("/data/messages.json")) {
//             Sample[] samples = new ObjectMapper().readValue(file, Sample[].class);

//             Message[] messages = new Message[samples.length];
//             for (int i = 0; i < samples.length; i++) {
//                 // new Message() sets the id, status and time. We replace its placeholder type and payload.
//                 messages[i] = new Message();
//                 messages[i].setType(samples[i].type());
//                 messages[i].setPayload(samples[i].payload().toString()); // JSON back to text
//             }
//             return messages;
//         }
//     }

//     /** STEP 4: puts the steps together. Returns how many messages were added. */
//     public int populateMessages() throws IOException, SQLException {
//         // try (...) closes the connection automatically, even if something goes wrong
//         try (Connection connection = connect()) {
//             // Every new Message gets a new id, so running this twice would store every
//             // sample twice. Only an empty table is populated.
//             if (hasMessages(connection)) {
//                 return 0;
//             }

//             Message[] messages = loadMessages();

//             // Group the INSERTs into one transaction: all the rows are saved, or none are.
//             connection.setAutoCommit(false);
//             for (Message message : messages) {
//                 saveMessage(connection, message);
//             }
//             connection.commit();

//             return messages.length;
//         }
//     }

//     /** Checks whether the Messages table already has at least one row. */
//     private boolean hasMessages(Connection connection) throws SQLException {
//         try (Statement statement = connection.createStatement();
//              ResultSet rows = statement.executeQuery("SELECT 1 FROM Messages LIMIT 1")) {
//             return rows.next(); // true if there is a row to move to
//         }
//     }
// }
	
