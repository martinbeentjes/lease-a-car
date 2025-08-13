package nl.martinbeentjes.leaseacar.domain.api.car;

public interface DeleteCarUseCase {
  /**
   * Deletes a car from the system.
   *
   * @param id the ID of the car to delete
   * @throws CarNotFoundException if the car with the given ID is not found
   */
  void deleteCar(Long id);
}
