package nl.martinbeentjes.leaseacar.domain.api.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface UpdateCarUseCase {
  /**
   * Updates an existing car in the system.
   *
   * @param id the ID of the car to update
   * @param car the updated car data
   * @return the updated car
   * @throws CarNotFoundException if the car with the given ID is not found
   */
  Car updateCar(Long id, Car car);
}
