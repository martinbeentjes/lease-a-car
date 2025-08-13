package nl.martinbeentjes.leaseacar.infra.persistance.car;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.spi.CarRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class CarRepositoryAdapter implements CarRepository {
  private final CarJpaRepository repository;
  private final CarPersistenceMapper mapper;

  public CarRepositoryAdapter(CarJpaRepository repository, CarPersistenceMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public Collection<Car> findAll(long offset, int limit) {
    return repository.findAll().stream().skip(offset).limit(limit).map(mapper::toDomain).toList();
  }

  @Override
  public long count() {
    return repository.count();
  }

  public Page<Car> findAllPaginated(Pageable pageable) {
    return repository.findAll(pageable).map(mapper::toDomain);
  }
}
