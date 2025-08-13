package nl.martinbeentjes.leaseacar.domain.model;

import java.math.BigDecimal;

/**
 * Domain model representing a lease rate calculation request.
 * Contains all the parameters needed to calculate a monthly lease rate.
 */
public record LeaseRateCalculationRequest(
    Long carId,
    long annualMileageKm,
    long durationMonths,
    BigDecimal interestRatePercent) {

  /**
   * Validates the request parameters.
   * 
   * @throws IllegalArgumentException if any parameter is invalid
   */
  public LeaseRateCalculationRequest {
    if (carId == null || carId <= 0) {
      throw new IllegalArgumentException("Car ID must be provided and greater than 0");
    }
    
    if (annualMileageKm <= 0) {
      throw new IllegalArgumentException("Annual mileage must be greater than 0");
    }
    
    if (durationMonths <= 0) {
      throw new IllegalArgumentException("Duration must be greater than 0");
    }
    
    if (interestRatePercent == null || interestRatePercent.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Interest rate must be non-negative");
    }
  }
}
