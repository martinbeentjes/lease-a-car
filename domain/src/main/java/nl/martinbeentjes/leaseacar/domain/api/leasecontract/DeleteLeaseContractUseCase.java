package nl.martinbeentjes.leaseacar.domain.api.leasecontract;

/** Use case for deleting lease contracts. */
public interface DeleteLeaseContractUseCase {

  /**
   * Deletes a lease contract by its ID.
   *
   * @param id the lease contract ID
   * @throws LeaseContractNotFoundException if the lease contract is not found
   */
  void deleteLeaseContract(Long id);
}
