package nl.martinbeentjes.leaseacar.domain.api.interestrate;

/** Use case for deleting interest rates. */
public interface DeleteInterestRateUseCase {

  /**
   * Deletes an interest rate by its ID.
   *
   * @param id the interest rate ID
   */
  void deleteInterestRate(Long id);
}
