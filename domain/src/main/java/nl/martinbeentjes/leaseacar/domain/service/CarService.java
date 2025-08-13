package nl.martinbeentjes.leaseacar.domain.service;

import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarsUseCase;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.spi.CarRepository;

import java.util.Collection;
import java.util.List;

@DomainService
public class CarService implements GetCarsUseCase {
    private final CarRepository carRepository;

    public CarService(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    @Override
    public Collection<Car> getAllCars() {
        return carRepository.findAll();
    }
}
