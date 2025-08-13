package nl.martinbeentjes.leaseacar.infra.rest.car;

import nl.martinbeentjes.leaseacar.domain.model.Car;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {

  public Car toDomain(CarDto dto) {
    if (dto == null) {
      return null;
    }

    return new Car(
        dto.getId(),
        dto.getMake(),
        dto.getModel(),
        dto.getVersion(),
        dto.getNumberOfDoors(),
        //        dto.getCo2Emission(),
        dto.getGrossPrice(),
        dto.getNettPrice(),
        dto.getHorsePower());
  }

  public CarDto toDto(Car car) {
    if (car == null) {
      return null;
    }

    return new CarDto(
        car.id(),
        car.make(),
        car.model(),
        car.version(),
        car.numberOfDoors(),
        //        car.co2Emission(),
        car.grossPrice(),
        car.nettPrice(),
        car.horsePower());
  }
}
