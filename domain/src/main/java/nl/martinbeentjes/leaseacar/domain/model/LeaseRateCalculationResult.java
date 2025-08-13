package nl.martinbeentjes.leaseacar.domain.model;

import java.math.BigDecimal;

/**
 * Domain model representing the result of a lease rate calculation.
 * Contains the calculated monthly lease rate and the input parameters used.
 */
public record LeaseRateCalculationResult(
    Car car,
    long annualMileageKm,
    long durationMonths,
    BigDecimal interestRatePercent,
    BigDecimal monthlyLeaseRate) {

  /**
   * Creates a lease rate calculation result.
   * 
   * @param car the car for which the lease rate was calculated
   * @param annualMileageKm the annual mileage used in the calculation
   * @param durationMonths the contract duration used in the calculation
   * @param interestRatePercent the interest rate used in the calculation
   * @param monthlyLeaseRate the calculated monthly lease rate
   */
  public LeaseRateCalculationResult {
    if (car == null) {
      throw new IllegalArgumentException("Car cannot be null");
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
    
    if (monthlyLeaseRate == null || monthlyLeaseRate.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Monthly lease rate must be non-negative");
    }
  }
}
