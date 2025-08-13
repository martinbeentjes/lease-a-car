package nl.martinbeentjes.leaseacar.domain.api.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface GetCarUseCase {
  /**
   * Retrieves a car by its ID.
   *
   * @param id the ID of the car to retrieve
   * @return the car with the given ID
   * @throws CarNotFoundException if the car with the given ID is not found
   */
  Car getCarById(Long id);
}
