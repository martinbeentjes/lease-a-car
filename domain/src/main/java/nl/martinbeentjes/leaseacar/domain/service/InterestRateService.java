package nl.martinbeentjes.leaseacar.domain.service;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.CreateInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.DeleteInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.GetInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.UpdateInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import nl.martinbeentjes.leaseacar.domain.spi.InterestRateRepository;

/** Domain service for interest rate operations. */
@DomainService
public class InterestRateService
    implements CreateInterestRateUseCase,
        GetInterestRateUseCase,
        UpdateInterestRateUseCase,
        DeleteInterestRateUseCase {

  private final InterestRateRepository interestRateRepository;

  public InterestRateService(InterestRateRepository interestRateRepository) {
    this.interestRateRepository = interestRateRepository;
  }

  @Override
  public InterestRate createInterestRate(InterestRate interestRate) {
    return interestRateRepository.save(interestRate);
  }

  @Override
  public Optional<InterestRate> getInterestRateById(Long id) {
    return interestRateRepository.findById(id);
  }

  @Override
  public Collection<InterestRate> getAllInterestRates() {
    return interestRateRepository.findAll();
  }

  @Override
  public Optional<InterestRate> getCurrentInterestRate() {
    return interestRateRepository.findCurrentInterestRate();
  }

  @Override
  public Optional<InterestRate> getInterestRateByDate(LocalDate date) {
    return interestRateRepository.findInterestRateByDate(date);
  }

  @Override
  public InterestRate updateInterestRate(Long id, InterestRate interestRate) {
    return interestRateRepository.update(id, interestRate);
  }

  @Override
  public void deleteInterestRate(Long id) {
    interestRateRepository.deleteById(id);
  }
}
