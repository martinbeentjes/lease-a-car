package nl.martinbeentjes.leaseacar.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Domain model representing an interest rate with a start date. This allows the lease company to
 * manage different interest rates over time.
 */
public record InterestRate(Long id, BigDecimal ratePercent, LocalDate startDate) {

  /**
   * Validates the interest rate parameters.
   *
   * @throws IllegalArgumentException if any parameter is invalid
   */
  public InterestRate {
    if (ratePercent == null) {
      throw new IllegalArgumentException("Interest rate cannot be null");
    }

    if (ratePercent.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Interest rate must be non-negative");
    }

    if (startDate == null) {
      throw new IllegalArgumentException("Start date cannot be null");
    }
  }

  /** Creates a new interest rate without an ID (for creation). */
  public static InterestRate create(BigDecimal ratePercent, LocalDate startDate) {
    return new InterestRate(null, ratePercent, startDate);
  }
}
