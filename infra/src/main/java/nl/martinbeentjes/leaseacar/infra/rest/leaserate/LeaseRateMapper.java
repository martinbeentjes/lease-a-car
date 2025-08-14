package nl.martinbeentjes.leaseacar.infra.rest.leaserate;

import java.math.BigDecimal;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.GetInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarMapper;
import org.springframework.stereotype.Component;

/** Mapper for converting between lease rate DTOs and domain models. */
@Component
public class LeaseRateMapper {
  private static final double fallbackInterestRate = 4.5;
  private final CarMapper carMapper;
  private final GetInterestRateUseCase getInterestRateUseCase;

  public LeaseRateMapper(CarMapper carMapper, GetInterestRateUseCase getInterestRateUseCase) {
    this.carMapper = carMapper;
    this.getInterestRateUseCase = getInterestRateUseCase;
  }

  /**
   * Converts a domain request to a DTO request. Uses the current interest rate from the database.
   */
  public LeaseRateCalculationRequest toDomain(LeaseRateCalculationRequestDto dto) {
    // Get the current interest rate from the database
    BigDecimal currentInterestRate =
        getInterestRateUseCase
            .getCurrentInterestRate()
            .map(InterestRate::ratePercent)
            .orElse(
                BigDecimal.valueOf(
                    fallbackInterestRate)); // Fallback to configured value if no rate is configured

    return new LeaseRateCalculationRequest(
        dto.carId(), dto.annualMileageKm(), dto.durationMonths(), currentInterestRate);
  }

  /** Converts a domain result to a DTO response. */
  public LeaseRateCalculationResponseDto toDto(LeaseRateCalculationResult result) {
    return new LeaseRateCalculationResponseDto(
        carMapper.toDto(result.car()),
        result.annualMileageKm(),
        result.durationMonths(),
        result.interestRatePercent(),
        result.monthlyLeaseRate());
  }
}
