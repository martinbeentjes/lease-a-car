package nl.martinbeentjes.leaseacar.domain.spi;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;

/** In-memory implementation of InterestRateRepository for testing purposes. */
public class InMemoryInterestRateRepository implements InterestRateRepository {

  private final Map<Long, InterestRate> interestRates = new HashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public InterestRate save(InterestRate interestRate) {
    if (interestRate.id() == null) {
      Long newId = idGenerator.getAndIncrement();
      InterestRate savedInterestRate =
          new InterestRate(newId, interestRate.ratePercent(), interestRate.startDate());
      interestRates.put(newId, savedInterestRate);
      return savedInterestRate;
    } else {
      interestRates.put(interestRate.id(), interestRate);
      return interestRate;
    }
  }

  @Override
  public Optional<InterestRate> findById(Long id) {
    return Optional.ofNullable(interestRates.get(id));
  }

  @Override
  public Collection<InterestRate> findAll() {
    return new ArrayList<>(interestRates.values());
  }

  @Override
  public Optional<InterestRate> findCurrentInterestRate() {
    return interestRates.values().stream().max(Comparator.comparing(InterestRate::startDate));
  }

  @Override
  public Optional<InterestRate> findInterestRateByDate(LocalDate date) {
    return interestRates.values().stream()
        .filter(ir -> !ir.startDate().isAfter(date))
        .max(Comparator.comparing(InterestRate::startDate));
  }

  @Override
  public InterestRate update(Long id, InterestRate interestRate) {
    if (!interestRates.containsKey(id)) {
      throw new IllegalArgumentException("Interest rate with ID " + id + " not found");
    }
    InterestRate updatedInterestRate =
        new InterestRate(id, interestRate.ratePercent(), interestRate.startDate());
    interestRates.put(id, updatedInterestRate);
    return updatedInterestRate;
  }

  @Override
  public void deleteById(Long id) {
    if (!interestRates.containsKey(id)) {
      throw new IllegalArgumentException("Interest rate with ID " + id + " not found");
    }
    interestRates.remove(id);
  }

  /** Clears all interest rates (useful for testing). */
  public void clear() {
    interestRates.clear();
    idGenerator.set(1);
  }
}
