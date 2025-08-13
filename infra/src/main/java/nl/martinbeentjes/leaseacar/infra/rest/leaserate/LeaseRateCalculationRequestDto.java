package nl.martinbeentjes.leaseacar.infra.rest.leaserate;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO for lease rate calculation requests.
 */
public record LeaseRateCalculationRequestDto(
    @JsonProperty("carId") @NotNull @Positive Long carId,
    @JsonProperty("annualMileageKm") @NotNull @Positive Long annualMileageKm,
    @JsonProperty("durationMonths") @NotNull @Positive Long durationMonths) {}
