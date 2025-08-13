package nl.martinbeentjes.leaseacar.infra.rest.leasecontract;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarDto;
import nl.martinbeentjes.leaseacar.infra.rest.customer.CustomerDto;

/** DTO for lease contract responses. */
public record LeaseContractResponseDto(
    @JsonProperty("id") Long id,
    @JsonProperty("customer") CustomerDto customer,
    @JsonProperty("car") CarDto car,
    @JsonProperty("annualMileageKm") Long annualMileageKm,
    @JsonProperty("durationMonths") Long durationMonths,
    @JsonProperty("interestRatePercent") BigDecimal interestRatePercent,
    @JsonProperty("monthlyLeaseRate") BigDecimal monthlyLeaseRate,
    @JsonProperty("startDate") LocalDate startDate,
    @JsonProperty("endDate") LocalDate endDate,
    @JsonProperty("status") LeaseContractStatus status) {}
