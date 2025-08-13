package nl.martinbeentjes.leaseacar.infra.persistance.leasecontract;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** JPA repository for lease contract entities. */
@Repository
public interface LeaseContractJpaRepository extends JpaRepository<LeaseContractEntity, Long> {

  /** Finds all lease contracts for a specific customer with pagination. */
  Page<LeaseContractEntity> findByCustomerId(Long customerId, Pageable pageable);

  /** Finds all lease contracts for a specific car with pagination. */
  Page<LeaseContractEntity> findByCarId(Long carId, Pageable pageable);

  /** Counts lease contracts for a specific customer. */
  long countByCustomerId(Long customerId);

  /** Counts lease contracts for a specific car. */
  long countByCarId(Long carId);

  /** Finds lease contracts by status. */
  Page<LeaseContractEntity> findByStatus(
      nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status, Pageable pageable);

  /** Counts lease contracts by status. */
  long countByStatus(nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status);
}
