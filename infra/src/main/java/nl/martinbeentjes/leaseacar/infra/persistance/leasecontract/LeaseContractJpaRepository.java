package nl.martinbeentjes.leaseacar.infra.persistance.leasecontract;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** JPA repository for lease contract entities. */
@Repository
public interface LeaseContractJpaRepository extends JpaRepository<LeaseContractEntity, Long> {

  /** Finds a lease contract by ID with customer and car eagerly fetched. */
  @EntityGraph(value = "LeaseContract.withCustomerAndCar")
  Optional<LeaseContractEntity> findById(Long id);

  /** Finds all lease contracts with customer and car eagerly fetched. */
  @EntityGraph(value = "LeaseContract.withCustomerAndCar")
  Page<LeaseContractEntity> findAll(Pageable pageable);

  /** Finds all lease contracts for a specific customer with pagination and eager fetching. */
  @EntityGraph(value = "LeaseContract.withCustomerAndCar")
  Page<LeaseContractEntity> findByCustomerId(Long customerId, Pageable pageable);

  /** Finds all lease contracts for a specific car with pagination and eager fetching. */
  @EntityGraph(value = "LeaseContract.withCustomerAndCar")
  Page<LeaseContractEntity> findByCarId(Long carId, Pageable pageable);

  /** Counts lease contracts for a specific customer. */
  long countByCustomerId(Long customerId);

  /** Counts lease contracts for a specific car. */
  long countByCarId(Long carId);

  /** Finds lease contracts by status with eager fetching. */
  @EntityGraph(value = "LeaseContract.withCustomerAndCar")
  Page<LeaseContractEntity> findByStatus(
      nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status, Pageable pageable);

  /** Counts lease contracts by status. */
  long countByStatus(nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status);
}
