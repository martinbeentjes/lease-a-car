package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;

/** Repository interface for lease contract persistence operations. */
public interface LeaseContractRepository {

  /**
   * Saves a lease contract and returns the saved version with generated ID.
   *
   * @param leaseContract the lease contract to save
   * @return the saved lease contract with generated ID
   */
  LeaseContract save(LeaseContract leaseContract);

  /**
   * Finds a lease contract by its ID.
   *
   * @param id the lease contract ID
   * @return the lease contract if found, empty otherwise
   */
  Optional<LeaseContract> findById(Long id);

  /**
   * Finds all lease contracts with pagination.
   *
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts
   */
  Collection<LeaseContract> findAll(long offset, int limit);

  /**
   * Finds all lease contracts for a specific customer.
   *
   * @param customerId the customer ID
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts for the customer
   */
  Collection<LeaseContract> findByCustomerId(Long customerId, long offset, int limit);

  /**
   * Finds all lease contracts for a specific car.
   *
   * @param carId the car ID
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts for the car
   */
  Collection<LeaseContract> findByCarId(Long carId, long offset, int limit);

  /**
   * Updates an existing lease contract.
   *
   * @param id the lease contract ID
   * @param leaseContract the updated lease contract
   * @return the updated lease contract
   */
  LeaseContract update(Long id, LeaseContract leaseContract);

  /**
   * Deletes a lease contract by its ID.
   *
   * @param id the lease contract ID
   */
  void deleteById(Long id);

  /**
   * Returns the total count of lease contracts.
   *
   * @return the total count
   */
  long count();

  /**
   * Returns the count of lease contracts for a specific customer.
   *
   * @param customerId the customer ID
   * @return the count of lease contracts for the customer
   */
  long countByCustomerId(Long customerId);

  /**
   * Returns the count of lease contracts for a specific car.
   *
   * @param carId the car ID
   * @return the count of lease contracts for the car
   */
  long countByCarId(Long carId);
}
