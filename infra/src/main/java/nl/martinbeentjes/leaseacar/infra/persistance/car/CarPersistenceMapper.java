package nl.martinbeentjes.leaseacar.infra.persistance.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;
import org.springframework.stereotype.Component;

@Component
public class CarPersistenceMapper {

  public CarEntity toEntity(Car car) {
    if (car == null) {
      return null;
    }

    CarEntity entity = new CarEntity();
    entity.setId(car.id());
    entity.setMake(car.make());
    entity.setModel(car.model());
    entity.setVersion(car.version());
    entity.setNumberOfDoors(car.numberOfDoors());
    //    entity.setCo2Emission(car.co2Emission());
    entity.setGrossPrice(car.grossPrice());
    entity.setNettPrice(car.nettPrice());
    entity.setHorsePower(car.horsePower());

    return entity;
  }

  public Car toDomain(CarEntity entity) {
    if (entity == null) {
      return null;
    }

    return new Car(
        entity.getId(),
        entity.getMake(),
        entity.getModel(),
        entity.getVersion(),
        entity.getNumberOfDoors(),
        //        entity.getCo2Emission(),
        entity.getGrossPrice(),
        entity.getNettPrice(),
        entity.getHorsePower());
  }
}
