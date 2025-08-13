package nl.martinbeentjes.leaseacar.infra.rest.leaserate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import nl.martinbeentjes.leaseacar.domain.api.CalculateLeaseRateUseCase;

/**
 * REST controller for lease rate calculations.
 */
@RestController
@RequestMapping("/v1/lease-rates")
public class LeaseRateController {

  private final CalculateLeaseRateUseCase calculateLeaseRateUseCase;
  private final LeaseRateMapper leaseRateMapper;

  public LeaseRateController(
      CalculateLeaseRateUseCase calculateLeaseRateUseCase, LeaseRateMapper leaseRateMapper) {
    this.calculateLeaseRateUseCase = calculateLeaseRateUseCase;
    this.leaseRateMapper = leaseRateMapper;
  }

  /**
   * Calculates the monthly lease rate for a car based on the provided parameters.
   *
   * @param request the lease rate calculation request
   * @return the calculated lease rate with all details
   */
  @PostMapping("/calculate")
  ResponseEntity<LeaseRateCalculationResponseDto> calculateLeaseRate(
      @Valid @RequestBody LeaseRateCalculationRequestDto request) {
    
    var domainRequest = leaseRateMapper.toDomain(request);
    var result = calculateLeaseRateUseCase.calculateLeaseRate(domainRequest);
    var response = leaseRateMapper.toDto(result);
    
    return ResponseEntity.ok(response);
  }
}
