package week11.projects.exception;

/**
 * Custom exception class used to handle database-related errors in the application.
 * 
 * This class extends {@link RuntimeException}, allowing unchecked exceptions
 * to be thrown and propagated without requiring explicit handling.
 * 
 * It’s used throughout the DAO and service layers to wrap lower-level
 * {@link java.sql.SQLException} and provide cleaner, more descriptive error messages.
 */
@SuppressWarnings("serial") // Suppresses compiler warning about missing serialVersionUID.
public class DbException extends RuntimeException {

  /**
   * Creates a new DbException with a custom error message.
   * The message is stored and managed by the parent {@link RuntimeException} class.
   * 
   * @param message A description of the error that occurred.
   */
  public DbException(String message) {
    super(message); // Pass message to the RuntimeException constructor.
  }

  /**
   * Creates a new DbException that wraps another Throwable (the cause).
   * Useful for rethrowing lower-level exceptions such as SQLException.
   * 
   * @param cause The original exception that triggered this one.
   */
  public DbException(Throwable cause) {
    super(cause); // Pass cause to the RuntimeException constructor.
  }

  /**
   * Creates a new DbException with both a message and a cause.
   * This provides a descriptive message while preserving the original stack trace.
   * 
   * @param message A description of the error that occurred.
   * @param cause The original exception that triggered this one.
   */
  public DbException(String message, Throwable cause) {
    super(message, cause); // Pass both message and cause to parent class.
  }
}
