package nl.martinbeentjes.leaseacar.domain.spi;

import nl.martinbeentjes.leaseacar.domain.model.Car;

import java.util.Collection;

public interface CarRepository {
    Collection<Car> findAll();
}
