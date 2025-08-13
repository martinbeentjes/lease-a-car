package nl.martinbeentjes.leaseacar.infra.rest.car;

import java.util.ArrayList;
import java.util.List;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.service.CarService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/cars")
public class CarController {
  private final CarService carService;
  private final CarMapper carMapper;

  public CarController(CarService carService, CarMapper carMapper) {
    this.carService = carService;
    this.carMapper = carMapper;
  }

  @GetMapping
  Page<CarDto> getCarsPaginated(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    Pageable pageable = PageRequest.of(page, size);
    List<CarDto> carPage =
        carService.getAllCars(pageable.getOffset(), pageable.getPageSize()).stream()
            .map(carMapper::toDto)
            .toList();
    Page<CarDto> result =
        new PageImpl<CarDto>(new ArrayList<>(carPage), pageable, carService.getTotal());
    return result;
  }

  @GetMapping("/{id}")
  ResponseEntity<CarDto> getCarById(@PathVariable Long id) {
    Car car = carService.getCarById(id);
    return ResponseEntity.ok(carMapper.toDto(car));
  }

  @PostMapping
  ResponseEntity<CarDto> createCar(@RequestBody CarDto carDto) {
    Car car = carMapper.toDomain(carDto);
    Car createdCar = carService.createCar(car);
    return ResponseEntity.status(HttpStatus.CREATED).body(carMapper.toDto(createdCar));
  }

  @PutMapping("/{id}")
  ResponseEntity<CarDto> updateCar(@PathVariable Long id, @RequestBody CarDto carDto) {
    Car car = carMapper.toDomain(carDto);
    Car updatedCar = carService.updateCar(id, car);
    return ResponseEntity.ok(carMapper.toDto(updatedCar));
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> deleteCar(@PathVariable Long id) {
    carService.deleteCar(id);
    return ResponseEntity.noContent().build();
  }
}
