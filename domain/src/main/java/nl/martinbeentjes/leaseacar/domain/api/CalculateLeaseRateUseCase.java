package nl.martinbeentjes.leaseacar.domain.api;

import nl.martinbeentjes.leaseacar.domain.exception.CarNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationRequest;
import nl.martinbeentjes.leaseacar.domain.model.LeaseRateCalculationResult;

/**
 * Use case for calculating lease rates for cars.
 * This combines car retrieval with lease rate calculation to provide a complete business operation.
 */
public interface CalculateLeaseRateUseCase {
  
  /**
   * Calculates the monthly lease rate for a car based on the provided parameters.
   * 
   * @param request the lease rate calculation request containing car ID and calculation parameters
   * @return the lease rate calculation result with the calculated monthly rate
   * @throws CarNotFoundException if the car with the specified ID is not found
   * @throws IllegalArgumentException if any of the calculation parameters are invalid
   */
  LeaseRateCalculationResult calculateLeaseRate(LeaseRateCalculationRequest request);
}
