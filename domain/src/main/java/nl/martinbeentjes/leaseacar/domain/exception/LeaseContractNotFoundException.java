package nl.martinbeentjes.leaseacar.domain.exception;

/** Exception thrown when a lease contract is not found. */
public class LeaseContractNotFoundException extends RuntimeException {

  public LeaseContractNotFoundException(Long id) {
    super("Lease contract with ID " + id + " not found");
  }

  public LeaseContractNotFoundException(String message) {
    super(message);
  }
}
