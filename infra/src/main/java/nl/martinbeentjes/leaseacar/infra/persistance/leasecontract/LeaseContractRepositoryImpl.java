package nl.martinbeentjes.leaseacar.infra.persistance.leasecontract;

import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.domain.spi.LeaseContractRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

/** Implementation of the lease contract repository using JPA. */
@Repository
public class LeaseContractRepositoryImpl implements LeaseContractRepository {

  private final LeaseContractJpaRepository jpaRepository;
  private final LeaseContractPersistenceMapper mapper;

  public LeaseContractRepositoryImpl(
      LeaseContractJpaRepository jpaRepository, LeaseContractPersistenceMapper mapper) {
    this.jpaRepository = jpaRepository;
    this.mapper = mapper;
  }

  @Override
  public LeaseContract save(LeaseContract leaseContract) {
    LeaseContractEntity entity = mapper.toEntity(leaseContract);
    LeaseContractEntity savedEntity = jpaRepository.save(entity);
    return mapper.toDomain(savedEntity);
  }

  @Override
  public Optional<LeaseContract> findById(Long id) {
    return jpaRepository.findById(id).map(mapper::toDomain);
  }

  @Override
  public Collection<LeaseContract> findAll(long offset, int limit) {
    Pageable pageable = PageRequest.of((int) (offset / limit), limit);
    return jpaRepository.findAll(pageable).getContent().stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public Collection<LeaseContract> findByCustomerId(Long customerId, long offset, int limit) {
    Pageable pageable = PageRequest.of((int) (offset / limit), limit);
    return jpaRepository.findByCustomerId(customerId, pageable).getContent().stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public Collection<LeaseContract> findByCarId(Long carId, long offset, int limit) {
    Pageable pageable = PageRequest.of((int) (offset / limit), limit);
    return jpaRepository.findByCarId(carId, pageable).getContent().stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public LeaseContract update(Long id, LeaseContract leaseContract) {
    if (!jpaRepository.existsById(id)) {
      throw new IllegalArgumentException("Lease contract with ID " + id + " not found");
    }

    LeaseContractEntity entity = mapper.toEntity(leaseContract);
    entity.setId(id);
    LeaseContractEntity updatedEntity = jpaRepository.save(entity);
    return mapper.toDomain(updatedEntity);
  }

  @Override
  public void deleteById(Long id) {
    if (!jpaRepository.existsById(id)) {
      throw new IllegalArgumentException("Lease contract with ID " + id + " not found");
    }
    jpaRepository.deleteById(id);
  }

  @Override
  public long count() {
    return jpaRepository.count();
  }

  @Override
  public long countByCustomerId(Long customerId) {
    return jpaRepository.countByCustomerId(customerId);
  }

  @Override
  public long countByCarId(Long carId) {
    return jpaRepository.countByCarId(carId);
  }
}
