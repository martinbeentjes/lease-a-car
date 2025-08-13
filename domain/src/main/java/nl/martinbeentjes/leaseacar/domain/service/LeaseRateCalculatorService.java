package nl.martinbeentjes.leaseacar.domain.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.LeaseRateCalculatorUseCase;

/**
 * Service for calculating lease rates based on the specified formula.
 *
 * <p>Formula: Leaserate = ((( mileage / 12 ) * duration ) / Nett price) + ((( Interest rate / 100 )
 * * Nett price) / 12 )
 *
 * <p>Where: - mileage: annual mileage in kilometers - duration: contract duration in months -
 * interest rate: annual interest rate as percentage - nett price: the nett price of the car
 */
@DomainService
public class LeaseRateCalculatorService implements LeaseRateCalculatorUseCase {

  private static final int MONTHS_PER_YEAR = 12;
  private static final int PERCENTAGE_DIVISOR = 100;
  private static final int DECIMAL_PLACES = 2;

  @Override
  public BigDecimal calculate(
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal nettPrice) {

    validateInputs(annualMileageKm, durationMonths, interestRatePercent, nettPrice);

    // First component: ((mileage / 12) * duration) / nettPrice
    BigDecimal monthlyMileage =
        BigDecimal.valueOf(annualMileageKm)
            .divide(BigDecimal.valueOf(MONTHS_PER_YEAR), DECIMAL_PLACES, RoundingMode.HALF_UP);

    BigDecimal totalMileageCost =
        monthlyMileage
            .multiply(BigDecimal.valueOf(durationMonths))
            .divide(nettPrice, DECIMAL_PLACES, RoundingMode.HALF_UP);

    // Second component: ((interest rate / 100) * nettPrice) / 12
    // Use higher precision for interest rate to avoid premature rounding
    BigDecimal monthlyInterestRate =
        interestRatePercent.divide(
            BigDecimal.valueOf(PERCENTAGE_DIVISOR), 4, RoundingMode.HALF_UP);

    BigDecimal monthlyInterestCost =
        monthlyInterestRate
            .multiply(nettPrice)
            .divide(BigDecimal.valueOf(MONTHS_PER_YEAR), DECIMAL_PLACES, RoundingMode.HALF_UP);

    // Total monthly lease rate
    return totalMileageCost.add(monthlyInterestCost).setScale(DECIMAL_PLACES, RoundingMode.HALF_UP);
  }

  /**
   * Validates the input parameters for the lease rate calculation.
   *
   * @param annualMileageKm annual mileage in kilometers
   * @param durationMonths contract duration in months
   * @param interestRatePercent annual interest rate as percentage
   * @param nettPrice the nett price of the car
   * @throws IllegalArgumentException if any parameter is invalid
   */
  private void validateInputs(
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal nettPrice) {

    if (annualMileageKm <= 0) {
      throw new IllegalArgumentException("Annual mileage must be greater than 0");
    }

    if (durationMonths <= 0) {
      throw new IllegalArgumentException("Duration must be greater than 0");
    }

    if (interestRatePercent == null || interestRatePercent.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Interest rate must be non-negative");
    }

    if (nettPrice == null || nettPrice.compareTo(BigDecimal.ZERO) <= 0) {
      throw new IllegalArgumentException("Nett price must be greater than 0");
    }
  }
}
