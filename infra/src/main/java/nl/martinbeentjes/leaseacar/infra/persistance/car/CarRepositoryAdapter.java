package nl.martinbeentjes.leaseacar.infra.persistance.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.spi.CarRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public class CarRepositoryAdapter implements CarRepository {
    private final CarJpaRepository repository;
    private final CarPersistenceMapper mapper;

    public CarRepositoryAdapter(CarJpaRepository repository, CarPersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Collection<Car> findAll() {
        return repository.findAll().stream().map(mapper::toDomain).toList();
    }
}
