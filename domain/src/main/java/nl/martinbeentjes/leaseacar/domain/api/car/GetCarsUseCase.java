package nl.martinbeentjes.leaseacar.domain.api.car;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface GetCarsUseCase {
  Collection<Car> getAllCars(long offset, int limit);

  long getTotal();
}
