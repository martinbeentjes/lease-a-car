package nl.martinbeentjes.leaseacar.infra.persistance.interestrate;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "interest_rates")
public class InterestRateEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id = null;

  @NotNull
  @Column(name = "rate_percent", precision = 5, scale = 2, nullable = false)
  private BigDecimal ratePercent;

  @NotNull
  @Column(name = "start_date", nullable = false, unique = true)
  private LocalDate startDate;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public BigDecimal getRatePercent() {
    return ratePercent;
  }

  public void setRatePercent(BigDecimal ratePercent) {
    this.ratePercent = ratePercent;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }
}
