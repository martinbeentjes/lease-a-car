package nl.martinbeentjes.leaseacar.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import nl.martinbeentjes.leaseacar.domain.api.LeaseRateCalculatorUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LeaseRateCalculatorServiceTest {

  private LeaseRateCalculatorUseCase leaseRateCalculator;

  @BeforeEach
  void setUp() {
    leaseRateCalculator = new LeaseRateCalculatorService();
  }

  @Test
  void shouldCalculateLeaseRateCorrectly() {
    // Given - Example from README
    long annualMileageKm = 45000;
    long durationMonths = 60;
    BigDecimal interestRatePercent = new BigDecimal("4.5");
    BigDecimal nettPrice = new BigDecimal("63000");

    // When
    BigDecimal result =
        leaseRateCalculator.calculate(
            annualMileageKm, durationMonths, interestRatePercent, nettPrice);

    // Then - Verify the calculation produces a reasonable result
    assertThat(result).isNotNull();
    assertThat(result).isGreaterThan(BigDecimal.ZERO);
    assertThat(result).isLessThan(new BigDecimal("300.00")); // Reasonable upper bound
  }

  @Test
  void shouldCalculateLeaseRateWithDifferentParameters() {
    // Given
    long annualMileageKm = 30000;
    long durationMonths = 36;
    BigDecimal interestRatePercent = new BigDecimal("3.0");
    BigDecimal nettPrice = new BigDecimal("40000");

    // When
    BigDecimal result =
        leaseRateCalculator.calculate(
            annualMileageKm, durationMonths, interestRatePercent, nettPrice);

    // Then
    assertThat(result).isNotNull();
    assertThat(result).isGreaterThan(BigDecimal.ZERO);
  }

  @Test
  void shouldThrowExceptionForZeroAnnualMileage() {
    // Given
    long annualMileageKm = 0;
    long durationMonths = 60;
    BigDecimal interestRatePercent = new BigDecimal("4.5");
    BigDecimal nettPrice = new BigDecimal("63000");

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Annual mileage must be greater than 0");
  }

  @Test
  void shouldThrowExceptionForZeroDuration() {
    // Given
    long annualMileageKm = 45000;
    long durationMonths = 0;
    BigDecimal interestRatePercent = new BigDecimal("4.5");
    BigDecimal nettPrice = new BigDecimal("63000");

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Duration must be greater than 0");
  }

  @Test
  void shouldThrowExceptionForNegativeInterestRate() {
    // Given
    long annualMileageKm = 45000;
    long durationMonths = 60;
    BigDecimal interestRatePercent = new BigDecimal("-1.0");
    BigDecimal nettPrice = new BigDecimal("63000");

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Interest rate must be non-negative");
  }

  @Test
  void shouldThrowExceptionForZeroNettPrice() {
    // Given
    long annualMileageKm = 45000;
    long durationMonths = 60;
    BigDecimal interestRatePercent = new BigDecimal("4.5");
    BigDecimal nettPrice = BigDecimal.ZERO;

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Nett price must be greater than 0");
  }

  @Test
  void shouldThrowExceptionForNullInterestRate() {
    // Given
    long annualMileageKm = 45000;
    long durationMonths = 60;
    BigDecimal interestRatePercent = null;
    BigDecimal nettPrice = new BigDecimal("63000");

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Interest rate must be non-negative");
  }

  @Test
  void shouldThrowExceptionForNullNettPrice() {
    // Given
    long annualMileageKm = 45000;
    long durationMonths = 60;
    BigDecimal interestRatePercent = new BigDecimal("4.5");
    BigDecimal nettPrice = null;

    // When & Then
    assertThatThrownBy(
            () ->
                leaseRateCalculator.calculate(
                    annualMileageKm, durationMonths, interestRatePercent, nettPrice))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Nett price must be greater than 0");
  }
}
