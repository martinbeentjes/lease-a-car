package nl.martinbeentjes.leaseacar.infra.rest.car;

import java.util.ArrayList;
import java.util.List;
import nl.martinbeentjes.leaseacar.domain.service.CarService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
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
}
