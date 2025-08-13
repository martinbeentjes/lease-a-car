package nl.martinbeentjes.leaseacar.infra.rest.leaserate;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;

import nl.martinbeentjes.leaseacar.infra.rest.car.CarDto;

/**
 * DTO for lease rate calculation responses.
 */
public record LeaseRateCalculationResponseDto(
    @JsonProperty("car") CarDto car,
    @JsonProperty("annualMileageKm") Long annualMileageKm,
    @JsonProperty("durationMonths") Long durationMonths,
    @JsonProperty("interestRatePercent") BigDecimal interestRatePercent,
    @JsonProperty("monthlyLeaseRate") BigDecimal monthlyLeaseRate) {}
