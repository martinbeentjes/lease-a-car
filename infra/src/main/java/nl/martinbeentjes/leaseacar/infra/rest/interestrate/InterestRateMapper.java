package nl.martinbeentjes.leaseacar.infra.rest.interestrate;

import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import org.springframework.stereotype.Component;

/** Mapper for converting between InterestRate DTOs and domain models. */
@Component
public class InterestRateMapper {

  /** Converts a domain model to a DTO. */
  public InterestRateDto toDto(InterestRate interestRate) {
    if (interestRate == null) {
      return null;
    }

    return new InterestRateDto(
        interestRate.id(), interestRate.ratePercent(), interestRate.startDate());
  }

  /** Converts a DTO to a domain model. */
  public InterestRate toDomain(InterestRateDto dto) {
    if (dto == null) {
      return null;
    }

    if (dto.id() == null) {
      return InterestRate.create(dto.ratePercent(), dto.startDate());
    }

    return new InterestRate(dto.id(), dto.ratePercent(), dto.startDate());
  }
}
