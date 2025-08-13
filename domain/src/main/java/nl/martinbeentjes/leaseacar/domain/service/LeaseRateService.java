package nl.martinbeentjes.leaseacar.domain.service;

import java.math.BigDecimal;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.CalculateLeaseRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.LeaseRateCalculatorUseCase;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarUseCase;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;

/**
 * Service for calculating lease rates for cars. This service combines car retrieval with lease rate
 * calculation to provide a complete business operation.
 */
@DomainService
public class LeaseRateService implements CalculateLeaseRateUseCase {

  private final GetCarUseCase getCarUseCase;
  private final LeaseRateCalculatorUseCase leaseRateCalculatorUseCase;

  public LeaseRateService(
      GetCarUseCase getCarUseCase, LeaseRateCalculatorUseCase leaseRateCalculatorUseCase) {
    this.getCarUseCase = getCarUseCase;
    this.leaseRateCalculatorUseCase = leaseRateCalculatorUseCase;
  }

  @Override
  public LeaseRateCalculationResult calculateLeaseRate(LeaseRateCalculationRequest request) {
    // Retrieve the car
    var car = getCarUseCase.getCarById(request.carId());

    // Convert nett price to BigDecimal for calculation
    BigDecimal nettPrice = BigDecimal.valueOf(car.nettPrice());

    // Calculate the lease rate
    BigDecimal monthlyLeaseRate =
        leaseRateCalculatorUseCase.calculate(
            request.annualMileageKm(),
            request.durationMonths(),
            request.interestRatePercent(),
            nettPrice);

    // Return the result
    return new LeaseRateCalculationResult(
        car,
        request.annualMileageKm(),
        request.durationMonths(),
        request.interestRatePercent(),
        monthlyLeaseRate);
  }
}
