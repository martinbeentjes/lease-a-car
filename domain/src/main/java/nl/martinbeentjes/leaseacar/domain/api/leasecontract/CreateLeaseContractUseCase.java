package nl.martinbeentjes.leaseacar.domain.api.leasecontract;

import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;

/** Use case for creating lease contracts. */
public interface CreateLeaseContractUseCase {

  /**
   * Creates a new lease contract.
   *
   * @param customerId the customer ID
   * @param carId the car ID
   * @param annualMileageKm the annual mileage in kilometers
   * @param durationMonths the contract duration in months
   * @param interestRatePercent the interest rate percentage
   * @param monthlyLeaseRate the calculated monthly lease rate
   * @param startDate the contract start date
   * @return the created lease contract
   */
  LeaseContract createLeaseContract(
      Long customerId,
      Long carId,
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal monthlyLeaseRate,
      LocalDate startDate);
}
