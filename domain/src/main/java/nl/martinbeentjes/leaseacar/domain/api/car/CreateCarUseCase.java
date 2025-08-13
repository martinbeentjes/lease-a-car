package nl.martinbeentjes.leaseacar.domain.api.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface CreateCarUseCase {
  /**
   * Creates a new car in the system.
   *
   * @param car the car to create
   * @return the created car with generated ID
   */
  Car createCar(Car car);
}
