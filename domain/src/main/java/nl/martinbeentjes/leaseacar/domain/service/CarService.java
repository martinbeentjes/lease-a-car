package nl.martinbeentjes.leaseacar.domain.service;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarsUseCase;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.spi.CarRepository;

@DomainService
public class CarService implements GetCarsUseCase {
  private final CarRepository carRepository;

  public CarService(CarRepository carRepository) {
    this.carRepository = carRepository;
  }

  @Override
  public Collection<Car> getAllCars(long offset, int limit) {
    return carRepository.findAll(offset, limit);
  }

  @Override
  public long getTotal() {
    return carRepository.count();
  }
}
