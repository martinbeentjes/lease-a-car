package nl.martinbeentjes.leaseacar.domain.exception;

public class CustomerNotFoundException extends RuntimeException {

  public CustomerNotFoundException(String message) {
    super(message);
  }

  public CustomerNotFoundException(long customerId) {
    super("Customer with id " + customerId + " not found");
  }
}
