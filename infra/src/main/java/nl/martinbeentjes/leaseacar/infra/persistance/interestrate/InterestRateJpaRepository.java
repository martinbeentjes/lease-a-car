package nl.martinbeentjes.leaseacar.infra.persistance.interestrate;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InterestRateJpaRepository extends JpaRepository<InterestRateEntity, Long> {

  /** Finds the interest rate with the most recent start date (current interest rate). */
  @Query("SELECT ir FROM InterestRateEntity ir ORDER BY ir.startDate DESC LIMIT 1")
  Optional<InterestRateEntity> findTopByOrderByStartDateDesc();

  /** Finds the interest rate that was active on a specific date. */
  @Query(
      "SELECT ir FROM InterestRateEntity ir WHERE ir.startDate <= :date ORDER BY ir.startDate DESC LIMIT 1")
  Optional<InterestRateEntity> findInterestRateByDate(@Param("date") LocalDate date);
}
