package nl.martinbeentjes.leaseacar.domain.exception;

/**
 * Exception thrown when a car with the specified ID is not found.
 */
public class CarNotFoundException extends RuntimeException {
  
  public CarNotFoundException(Long id) {
    super("Car with ID " + id + " not found");
  }
  
  public CarNotFoundException(String message) {
    super(message);
  }
  
  public CarNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
