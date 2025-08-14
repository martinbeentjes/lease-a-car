package nl.martinbeentjes.leaseacar.domain.api.interestrate;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;

/** Use case for retrieving interest rates. */
public interface GetInterestRateUseCase {

  /**
   * Gets an interest rate by its ID.
   *
   * @param id the interest rate ID
   * @return the interest rate if found, empty otherwise
   */
  Optional<InterestRate> getInterestRateById(Long id);

  /**
   * Gets all interest rates.
   *
   * @return all interest rates
   */
  Collection<InterestRate> getAllInterestRates();

  /**
   * Gets the current interest rate (the one with the most recent start date).
   *
   * @return the current interest rate if any exists, empty otherwise
   */
  Optional<InterestRate> getCurrentInterestRate();

  /**
   * Gets the interest rate that was active on a specific date.
   *
   * @param date the date to check
   * @return the interest rate active on that date if any exists, empty otherwise
   */
  Optional<InterestRate> getInterestRateByDate(LocalDate date);
}
