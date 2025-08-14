package nl.martinbeentjes.leaseacar.infra.persistance.interestrate;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.stream.Collectors;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import nl.martinbeentjes.leaseacar.domain.spi.InterestRateRepository;
import org.springframework.stereotype.Repository;

/** Repository adapter for InterestRate that implements the domain repository interface. */
@Repository
public class InterestRateRepositoryAdapter implements InterestRateRepository {

  private final InterestRateJpaRepository jpaRepository;
  private final InterestRatePersistenceMapper mapper;

  public InterestRateRepositoryAdapter(
      InterestRateJpaRepository jpaRepository, InterestRatePersistenceMapper mapper) {
    this.jpaRepository = jpaRepository;
    this.mapper = mapper;
  }

  @Override
  public InterestRate save(InterestRate interestRate) {
    InterestRateEntity entity = mapper.toEntity(interestRate);
    InterestRateEntity savedEntity = jpaRepository.save(entity);
    return mapper.toDomain(savedEntity);
  }

  @Override
  public Optional<InterestRate> findById(Long id) {
    return jpaRepository.findById(id).map(mapper::toDomain);
  }

  @Override
  public Collection<InterestRate> findAll() {
    return jpaRepository.findAll().stream().map(mapper::toDomain).collect(Collectors.toList());
  }

  @Override
  public Optional<InterestRate> findCurrentInterestRate() {
    return jpaRepository.findTopByOrderByStartDateDesc().map(mapper::toDomain);
  }

  @Override
  public Optional<InterestRate> findInterestRateByDate(LocalDate date) {
    return jpaRepository.findInterestRateByDate(date).map(mapper::toDomain);
  }

  @Override
  public InterestRate update(Long id, InterestRate interestRate) {
    if (!jpaRepository.existsById(id)) {
      throw new IllegalArgumentException("Interest rate with ID " + id + " not found");
    }

    InterestRateEntity entity = mapper.toEntity(interestRate);
    entity.setId(id);
    InterestRateEntity updatedEntity = jpaRepository.save(entity);
    return mapper.toDomain(updatedEntity);
  }

  @Override
  public void deleteById(Long id) {
    if (!jpaRepository.existsById(id)) {
      throw new IllegalArgumentException("Interest rate with ID " + id + " not found");
    }
    jpaRepository.deleteById(id);
  }
}
