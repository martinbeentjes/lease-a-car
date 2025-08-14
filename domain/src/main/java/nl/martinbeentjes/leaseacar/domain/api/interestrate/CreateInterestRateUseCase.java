package nl.martinbeentjes.leaseacar.domain.api.interestrate;

import nl.martinbeentjes.leaseacar.domain.model.InterestRate;

/** Use case for creating interest rates. */
public interface CreateInterestRateUseCase {

  /**
   * Creates a new interest rate.
   *
   * @param interestRate the interest rate to create
   * @return the created interest rate with generated ID
   */
  InterestRate createInterestRate(InterestRate interestRate);
}
