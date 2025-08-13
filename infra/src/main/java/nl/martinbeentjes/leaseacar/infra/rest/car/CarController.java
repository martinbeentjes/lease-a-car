package nl.martinbeentjes.leaseacar.infra.rest.car;

import nl.martinbeentjes.leaseacar.domain.service.CarService;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarRepositoryAdapter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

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
    Collection<CarDto> getAllCars() {
        return carService.getAllCars().stream().map(carMapper::toDto).toList();
    }
}
