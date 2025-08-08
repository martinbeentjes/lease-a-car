package nl.martinbeentjes.leaseacar.domain.api;

import java.math.BigDecimal;

public interface LeaseRateCalculatorUseCase {
  BigDecimal calculate(
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal nettPrice);
}
