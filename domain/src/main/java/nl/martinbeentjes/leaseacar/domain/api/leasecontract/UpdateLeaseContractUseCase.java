package nl.martinbeentjes.leaseacar.domain.api.leasecontract;

import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus;

/** Use case for updating lease contracts. */
public interface UpdateLeaseContractUseCase {

  /**
   * Updates the status of a lease contract.
   *
   * @param id the lease contract ID
   * @param status the new status
   * @return the updated lease contract
   * @throws LeaseContractNotFoundException if the lease contract is not found
   */
  LeaseContract updateLeaseContractStatus(Long id, LeaseContractStatus status);

  /**
   * Updates a lease contract with new data.
   *
   * @param id the lease contract ID
   * @param leaseContract the updated lease contract data
   * @return the updated lease contract
   * @throws LeaseContractNotFoundException if the lease contract is not found
   */
  LeaseContract updateLeaseContract(Long id, LeaseContract leaseContract);
}
