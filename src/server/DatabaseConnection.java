package server;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection - Manages a single JDBC connection to MySQL (Singleton pattern).
 *
 * This class ensures only one database connection is open at a time.
 * If the connection is closed or null, it creates a new one automatically.
 *
 * Configuration:
 *   - Host     : localhost
 *   - Port     : 3306 (default MySQL port)
 *   - Database : auth_system
 *   - User     : root
 *   - Password : (empty by default — change to match your MySQL setup)
 *
 * Prerequisite:
 *   Place the MySQL Connector/J JAR file inside the /lib folder.
 *   Download from: https://dev.mysql.com/downloads/connector/j/
 */
public class DatabaseConnection {

    // ─── Database Configuration ───────────────────────────────────────────────

    /** Full JDBC connection URL */
    private static final String URL      = "jdbc:mysql://localhost:3306/auth_system";

    /** MySQL username */
    private static final String DB_USER  = "root";

    /** MySQL password */
    private static final String DB_PASS  = "37937911";

    /** Singleton connection instance */
    private static Connection connection = null;

    // ─── Private constructor to prevent instantiation ─────────────────────────

    private DatabaseConnection() {}

    // ─── Public accessor ─────────────────────────────────────────────────────

    /**
     * Returns the active database connection.
     * Creates a new connection if none exists or if the current one is closed.
     *
     * @return Active java.sql.Connection object
     * @throws SQLException If connection to MySQL fails
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Explicitly load the MySQL JDBC driver (required for some JDK versions)
                Class.forName("com.mysql.cj.jdbc.Driver");

                // Establish connection to MySQL
                connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
                System.out.println("[DB] Connected to MySQL database: auth_system");

            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "MySQL JDBC Driver not found!\n" +
                    "Please place mysql-connector-j-*.jar in the /lib folder.\n" +
                    "Download: https://dev.mysql.com/downloads/connector/j/",
                    e
                );
            }
        }
        return connection;
    }

    /**
     * Closes the database connection safely.
     * Call this when the server is shutting down.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("[DB] Database connection closed.");
            } catch (SQLException e) {
                System.err.println("[DB] Error closing connection: " + e.getMessage());
            }
        }
    }
}
