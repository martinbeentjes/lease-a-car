package nl.martinbeentjes.leaseacar.domain.service;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.car.CreateCarUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.DeleteCarUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarsUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.UpdateCarUseCase;
import nl.martinbeentjes.leaseacar.domain.exception.CarNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.spi.CarRepository;

@DomainService
public class CarService
    implements GetCarsUseCase, GetCarUseCase, CreateCarUseCase, UpdateCarUseCase, DeleteCarUseCase {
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

  @Override
  public Car getCarById(Long id) {
    return carRepository.findById(id).orElseThrow(() -> new CarNotFoundException(id));
  }

  @Override
  public Car createCar(Car car) {
    // For creation, we want to ensure the ID is null so a new one is generated
    Car carToCreate =
        new Car(
            null,
            car.make(),
            car.model(),
            car.version(),
            car.numberOfDoors(),
            car.grossPrice(),
            car.nettPrice(),
            car.horsePower());
    return carRepository.save(carToCreate);
  }

  @Override
  public Car updateCar(Long id, Car car) {
    // First check if the car exists
    if (!carRepository.findById(id).isPresent()) {
      throw new CarNotFoundException(id);
    }

    // Create updated car with the existing ID
    Car carToUpdate =
        new Car(
            id,
            car.make(),
            car.model(),
            car.version(),
            car.numberOfDoors(),
            car.grossPrice(),
            car.nettPrice(),
            car.horsePower());
    return carRepository.save(carToUpdate);
  }

  @Override
  public void deleteCar(Long id) {
    if (!carRepository.findById(id).isPresent()) {
      throw new CarNotFoundException(id);
    }
    carRepository.deleteById(id);
  }
}
