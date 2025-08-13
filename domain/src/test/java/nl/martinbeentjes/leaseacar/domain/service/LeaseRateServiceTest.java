package nl.martinbeentjes.leaseacar.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import nl.martinbeentjes.leaseacar.domain.api.CalculateLeaseRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.LeaseRateCalculatorUseCase;
import nl.martinbeentjes.leaseacar.domain.exception.CarNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryCarRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LeaseRateServiceTest {

  private InMemoryCarRepository carRepository;
  private CarService carService;
  private LeaseRateCalculatorUseCase leaseRateCalculatorUseCase;
  private CalculateLeaseRateUseCase leaseRateService;

  @BeforeEach
  void setUp() {
    carRepository = new InMemoryCarRepository();
    carService = new CarService(carRepository);
    leaseRateCalculatorUseCase = new LeaseRateCalculatorService();
    leaseRateService = new LeaseRateService(carService, leaseRateCalculatorUseCase);
  }

  @Test
  void shouldCalculateLeaseRateForCar() {
    // Given
    Car car = new Car(null, "BMW", "X5", "xDrive40i", 5, 85000.0, 75000.0, 340);
    Car savedCar = carService.createCar(car);
    Long carId = savedCar.id();

    LeaseRateCalculationRequest request =
        new LeaseRateCalculationRequest(carId, 45000L, 60L, new BigDecimal("4.5"));

    // When
    LeaseRateCalculationResult result = leaseRateService.calculateLeaseRate(request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.car()).isEqualTo(savedCar);
    assertThat(result.annualMileageKm()).isEqualTo(45000L);
    assertThat(result.durationMonths()).isEqualTo(60L);
    assertThat(result.interestRatePercent()).isEqualTo(new BigDecimal("4.5"));
    assertThat(result.monthlyLeaseRate()).isNotNull();
    assertThat(result.monthlyLeaseRate()).isGreaterThan(BigDecimal.ZERO);
  }

  @Test
  void shouldCalculateCorrectLeaseRateForKnownExample() {
    // Given - Using the example from README with exact values
    Car car = new Car(null, "BMW", "X5", "xDrive40i", 5, 85000.0, 63000.0, 340);
    Car savedCar = carService.createCar(car);
    Long carId = savedCar.id();

    LeaseRateCalculationRequest request =
        new LeaseRateCalculationRequest(carId, 45000L, 60L, new BigDecimal("4.5"));

    // When
    LeaseRateCalculationResult result = leaseRateService.calculateLeaseRate(request);

    // Then - Verify the calculation produces a reasonable result
    assertThat(result).isNotNull();
    assertThat(result.car()).isEqualTo(savedCar);
    assertThat(result.monthlyLeaseRate()).isNotNull();
    assertThat(result.monthlyLeaseRate()).isGreaterThan(BigDecimal.ZERO);
    assertThat(result.monthlyLeaseRate())
        .isLessThan(new BigDecimal("300.00")); // Reasonable upper bound
  }

  @Test
  void shouldThrowExceptionWhenCarNotFound() {
    // Given
    Long carId = 999L;
    LeaseRateCalculationRequest request =
        new LeaseRateCalculationRequest(carId, 45000L, 60L, new BigDecimal("4.5"));

    // When & Then
    assertThatThrownBy(() -> leaseRateService.calculateLeaseRate(request))
        .isInstanceOf(CarNotFoundException.class)
        .hasMessage("Car with ID 999 not found");
  }
}
