package nl.martinbeentjes.leaseacar.domain.service;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import nl.martinbeentjes.leaseacar.domain.api.CalculateLeaseRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.LeaseRateCalculatorUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarUseCase;
import nl.martinbeentjes.leaseacar.domain.exception.CarNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;

@ExtendWith(MockitoExtension.class)
class LeaseRateServiceTest {

  @Mock
  private GetCarUseCase getCarUseCase;

  @Mock
  private LeaseRateCalculatorUseCase leaseRateCalculatorUseCase;

  private CalculateLeaseRateUseCase leaseRateService;

  @BeforeEach
  void setUp() {
    leaseRateService = new LeaseRateService(getCarUseCase, leaseRateCalculatorUseCase);
  }

  @Test
  void shouldCalculateLeaseRateForCar() {
    // Given
    Long carId = 1L;
    Car car = new Car(carId, "BMW", "X5", "xDrive40i", 5, 85000.0, 75000.0, 340);
    
    LeaseRateCalculationRequest request = new LeaseRateCalculationRequest(
        carId, 45000L, 60L, new BigDecimal("4.5"));
    
    BigDecimal expectedMonthlyRate = new BigDecimal("239.76");
    
    when(getCarUseCase.getCarById(carId)).thenReturn(car);
    when(leaseRateCalculatorUseCase.calculate(
        45000L, 60L, new BigDecimal("4.5"), new BigDecimal("75000.0")))
        .thenReturn(expectedMonthlyRate);

    // When
    LeaseRateCalculationResult result = leaseRateService.calculateLeaseRate(request);

    // Then
    assertThat(result).isNotNull();
    assertThat(result.car()).isEqualTo(car);
    assertThat(result.annualMileageKm()).isEqualTo(45000L);
    assertThat(result.durationMonths()).isEqualTo(60L);
    assertThat(result.interestRatePercent()).isEqualTo(new BigDecimal("4.5"));
    assertThat(result.monthlyLeaseRate()).isEqualTo(expectedMonthlyRate);
  }

  @Test
  void shouldThrowExceptionWhenCarNotFound() {
    // Given
    Long carId = 999L;
    LeaseRateCalculationRequest request = new LeaseRateCalculationRequest(
        carId, 45000L, 60L, new BigDecimal("4.5"));
    
    when(getCarUseCase.getCarById(carId)).thenThrow(new CarNotFoundException(carId));

    // When & Then
    assertThatThrownBy(() -> leaseRateService.calculateLeaseRate(request))
        .isInstanceOf(CarNotFoundException.class)
        .hasMessage("Car with ID 999 not found");
  }

  @Test
  void shouldThrowExceptionForInvalidRequest() {
    // Given
    LeaseRateCalculationRequest request = new LeaseRateCalculationRequest(
        null, 45000L, 60L, new BigDecimal("4.5"));

    // When & Then
    assertThatThrownBy(() -> leaseRateService.calculateLeaseRate(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Car ID must be provided and greater than 0");
  }
}
