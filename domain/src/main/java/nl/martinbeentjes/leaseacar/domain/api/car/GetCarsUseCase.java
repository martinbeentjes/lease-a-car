package nl.martinbeentjes.leaseacar.domain.api.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;

import java.util.Collection;
import java.util.List;

public interface GetCarsUseCase {
    Collection<Car> getAllCars();
}
