package nl.martinbeentjes.leaseacar.domain.spi;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;

/** Repository interface for interest rate operations. */
public interface InterestRateRepository {

  /**
   * Saves an interest rate.
   *
   * @param interestRate the interest rate to save
   * @return the saved interest rate with generated ID
   */
  InterestRate save(InterestRate interestRate);

  /**
   * Finds an interest rate by its ID.
   *
   * @param id the interest rate ID
   * @return the interest rate if found, empty otherwise
   */
  Optional<InterestRate> findById(Long id);

  /**
   * Finds all interest rates.
   *
   * @return all interest rates
   */
  Collection<InterestRate> findAll();

  /**
   * Finds the current interest rate (the one with the most recent start date).
   *
   * @return the current interest rate if any exists, empty otherwise
   */
  Optional<InterestRate> findCurrentInterestRate();

  /**
   * Finds the interest rate that was active on a specific date.
   *
   * @param date the date to check
   * @return the interest rate active on that date if any exists, empty otherwise
   */
  Optional<InterestRate> findInterestRateByDate(LocalDate date);

  /**
   * Updates an existing interest rate.
   *
   * @param id the interest rate ID
   * @param interestRate the updated interest rate data
   * @return the updated interest rate
   */
  InterestRate update(Long id, InterestRate interestRate);

  /**
   * Deletes an interest rate by its ID.
   *
   * @param id the interest rate ID
   */
  void deleteById(Long id);
}
