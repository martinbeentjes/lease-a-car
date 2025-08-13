package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Collection;
import java.util.Optional;

import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface CarRepository {
  /**
   * Finds all cars with pagination.
   *
   * @param offset the offset for pagination
   * @param limit the maximum number of cars to return
   * @return collection of cars
   */
  Collection<Car> findAll(long offset, int limit);

  /**
   * Counts the total number of cars.
   *
   * @return the total count
   */
  long count();

  /**
   * Finds a car by its ID.
   *
   * @param id the car ID
   * @return optional containing the car if found
   */
  Optional<Car> findById(Long id);

  /**
   * Saves a car (creates or updates).
   *
   * @param car the car to save
   * @return the saved car with generated ID if new
   */
  Car save(Car car);

  /**
   * Deletes a car by its ID.
   *
   * @param id the car ID to delete
   */
  void deleteById(Long id);
}
