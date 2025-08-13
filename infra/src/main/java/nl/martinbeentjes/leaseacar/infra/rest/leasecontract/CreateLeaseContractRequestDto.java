package nl.martinbeentjes.leaseacar.infra.rest.leasecontract;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/** DTO for creating lease contracts. */
public record CreateLeaseContractRequestDto(
    @JsonProperty("customerId") @NotNull @Positive Long customerId,
    @JsonProperty("carId") @NotNull @Positive Long carId,
    @JsonProperty("annualMileageKm") @NotNull @Positive Long annualMileageKm,
    @JsonProperty("durationMonths") @NotNull @Positive Long durationMonths,
    @JsonProperty("interestRatePercent") @NotNull BigDecimal interestRatePercent,
    @JsonProperty("monthlyLeaseRate") @NotNull BigDecimal monthlyLeaseRate,
    @JsonProperty("startDate") @NotNull LocalDate startDate) {}
