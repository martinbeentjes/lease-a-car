package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.model.Car;

public interface CarRepository {
  Collection<Car> findAll(long offset, int limit);

  long count();
}
