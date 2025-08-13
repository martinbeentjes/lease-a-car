package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import nl.martinbeentjes.leaseacar.domain.model.Car;

public class InMemoryCarRepository implements CarRepository {
  private final Map<Long, Car> cars = new HashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public Collection<Car> findAll(long offset, int limit) {
    return cars.values().stream().skip(offset).limit(limit).collect(Collectors.toList());
  }

  @Override
  public long count() {
    return cars.size();
  }

  @Override
  public Optional<Car> findById(Long id) {
    return Optional.ofNullable(cars.get(id));
  }

  @Override
  public Car save(Car car) {
    if (car.id() == null) {
      // Create new car
      long id = idGenerator.getAndIncrement();
      Car carWithId =
          new Car(
              id,
              car.make(),
              car.model(),
              car.version(),
              car.numberOfDoors(),
              car.grossPrice(),
              car.nettPrice(),
              car.horsePower());
      cars.put(id, carWithId);
      return carWithId;
    } else {
      // Update existing car
      cars.put(car.id(), car);
      return car;
    }
  }

  @Override
  public void deleteById(Long id) {
    cars.remove(id);
  }

  // Helper methods for testing
  public void clear() {
    cars.clear();
    idGenerator.set(1);
  }

  public int size() {
    return cars.size();
  }
}
