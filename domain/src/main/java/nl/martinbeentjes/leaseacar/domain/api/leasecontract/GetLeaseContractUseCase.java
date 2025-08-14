package nl.martinbeentjes.leaseacar.domain.api.leasecontract;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;

/** Use case for retrieving lease contracts. */
public interface GetLeaseContractUseCase {

  /**
   * Gets a lease contract by its ID.
   *
   * @param id the lease contract ID
   * @return the lease contract
   * @throws LeaseContractNotFoundException if the lease contract is not found
   */
  LeaseContract getLeaseContractById(Long id);

  /**
   * Gets all lease contracts with pagination.
   *
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts
   */
  Collection<LeaseContract> getAllLeaseContracts(long offset, int limit);

  /**
   * Gets all lease contracts for a specific customer.
   *
   * @param customerId the customer ID
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts for the customer
   */
  Collection<LeaseContract> getLeaseContractsByCustomerId(Long customerId, long offset, int limit);

  /**
   * Gets all lease contracts for a specific car.
   *
   * @param carId the car ID
   * @param offset the offset for pagination
   * @param limit the maximum number of results
   * @return collection of lease contracts for the car
   */
  Collection<LeaseContract> getLeaseContractsByCarId(Long carId, long offset, int limit);

  /**
   * Gets the total count of lease contracts.
   *
   * @return the total count
   */
  long getTotalCount();

  /**
   * Gets the count of lease contracts for a specific customer.
   *
   * @param customerId the customer ID
   * @return the count of lease contracts for the customer
   */
  long getCountByCustomerId(Long customerId);

  /**
   * Gets the count of lease contracts for a specific car.
   *
   * @param carId the car ID
   * @return the count of lease contracts for the car
   */
  long getCountByCarId(Long carId);
}
