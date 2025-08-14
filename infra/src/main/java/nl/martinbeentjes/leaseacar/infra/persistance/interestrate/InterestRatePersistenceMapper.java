package nl.martinbeentjes.leaseacar.infra.persistance.interestrate;

import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import org.springframework.stereotype.Component;

/** Mapper for converting between InterestRate domain model and InterestRateEntity. */
@Component
public class InterestRatePersistenceMapper {

  /** Converts an InterestRateEntity to an InterestRate domain model. */
  public InterestRate toDomain(InterestRateEntity entity) {
    if (entity == null) {
      return null;
    }

    return new InterestRate(entity.getId(), entity.getRatePercent(), entity.getStartDate());
  }

  /** Converts an InterestRate domain model to an InterestRateEntity. */
  public InterestRateEntity toEntity(InterestRate interestRate) {
    if (interestRate == null) {
      return null;
    }

    InterestRateEntity entity = new InterestRateEntity();
    entity.setId(interestRate.id());
    entity.setRatePercent(interestRate.ratePercent());
    entity.setStartDate(interestRate.startDate());
    return entity;
  }
}
