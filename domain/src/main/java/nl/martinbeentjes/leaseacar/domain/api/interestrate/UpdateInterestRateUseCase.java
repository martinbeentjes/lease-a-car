package nl.martinbeentjes.leaseacar.domain.api.interestrate;

import nl.martinbeentjes.leaseacar.domain.model.InterestRate;

/** Use case for updating interest rates. */
public interface UpdateInterestRateUseCase {

  /**
   * Updates an existing interest rate.
   *
   * @param id the interest rate ID
   * @param interestRate the updated interest rate data
   * @return the updated interest rate
   */
  InterestRate updateInterestRate(Long id, InterestRate interestRate);
}
