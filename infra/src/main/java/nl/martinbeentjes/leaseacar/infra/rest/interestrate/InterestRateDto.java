package nl.martinbeentjes.leaseacar.infra.rest.interestrate;

import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO for interest rate operations. */
public record InterestRateDto(Long id, BigDecimal ratePercent, LocalDate startDate) {}
