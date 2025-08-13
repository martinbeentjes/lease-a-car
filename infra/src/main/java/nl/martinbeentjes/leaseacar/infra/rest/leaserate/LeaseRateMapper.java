package nl.martinbeentjes.leaseacar.infra.rest.leaserate;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarMapper;

/**
 * Mapper for converting between lease rate DTOs and domain models.
 */
@Component
public class LeaseRateMapper {

  private final CarMapper carMapper;

  public LeaseRateMapper(CarMapper carMapper) {
    this.carMapper = carMapper;
  }

  /**
   * Converts a domain request to a DTO request.
   * Note: This method adds a default interest rate since the DTO doesn't include it.
   */
  public LeaseRateCalculationRequest toDomain(LeaseRateCalculationRequestDto dto) {
    // Use a default interest rate of 4.5% as per the README example
    BigDecimal defaultInterestRate = new BigDecimal("4.5");
    
    return new LeaseRateCalculationRequest(
        dto.carId(),
        dto.annualMileageKm(),
        dto.durationMonths(),
        defaultInterestRate);
  }

  /**
   * Converts a domain result to a DTO response.
   */
  public LeaseRateCalculationResponseDto toDto(LeaseRateCalculationResult result) {
    return new LeaseRateCalculationResponseDto(
        carMapper.toDto(result.car()),
        result.annualMileageKm(),
        result.durationMonths(),
        result.interestRatePercent(),
        result.monthlyLeaseRate());
  }
}
