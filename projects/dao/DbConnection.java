package week11.projects.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import week11.projects.exception.DbException;

/**
 * The DbConnection class is responsible for establishing a connection to the MySQL database.
 * It provides a static method that creates and returns a valid JDBC Connection object.
 * 
 * This class centralizes database connection details (host, port, schema, credentials)
 * so they can easily be managed or modified from a single place.
 */
public class DbConnection {

  // Database connection settings.
  private static String HOST = "localhost";        // Database host (typically localhost for local dev).
  private static String PASSWORD = "Harambe69!";   // Database password for authentication.
  private static int PORT = 3306;                  // Default MySQL port number.
  private static String SCHEMA = "projects";       // The database schema (or database name).
  private static String USER = "root";             // MySQL username with schema access.

  /**
   * Establishes and returns a JDBC connection to the MySQL database using the parameters above.
   * 
   * @return A valid {@link Connection} object if successful.
   * @throws DbException If unable to connect to the database.
   */
  public static Connection getConnection() {
    // Build the JDBC connection string (URI) dynamically using the connection settings.
    String uri = String.format(
        "jdbc:mysql://%s:%d/%s?user=%s&password=%s", 
        HOST, PORT, SCHEMA, USER, PASSWORD);

    try {
      // Attempt to create a connection using the DriverManager.
      Connection conn = DriverManager.getConnection(uri);

      // Print confirmation if connection is successful (for debugging purposes).
      System.out.println("Connection to schema '" + SCHEMA + "' is successful.");

      // Return the established connection.
      return conn;
    } 
    catch (SQLException e) {
      // Print an error message to the console if connection fails.
      System.out.println("Unable to get connection at " + uri);
      System.out.println("Error: " + e.getMessage());
      e.printStackTrace();

      // Wrap the SQLException in a custom DbException for cleaner error handling.
      throw new DbException("Unable to get connection at " + uri);
    }
  }
}
