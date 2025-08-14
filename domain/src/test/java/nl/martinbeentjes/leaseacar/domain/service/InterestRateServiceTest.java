package nl.martinbeentjes.leaseacar.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryInterestRateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InterestRateServiceTest {

  private InMemoryInterestRateRepository repository;
  private InterestRateService service;

  @BeforeEach
  void setUp() {
    repository = new InMemoryInterestRateRepository();
    service = new InterestRateService(repository);
  }

  @Test
  void shouldCreateInterestRate() {
    // Given
    InterestRate interestRate =
        InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    // When
    InterestRate created = service.createInterestRate(interestRate);

    // Then
    assertThat(created).isNotNull();
    assertThat(created.id()).isNotNull();
    assertThat(created.ratePercent()).isEqualTo(new BigDecimal("4.5"));
    assertThat(created.startDate()).isEqualTo(LocalDate.of(2024, 1, 1));
  }

  @Test
  void shouldFindInterestRateById() {
    // Given
    InterestRate interestRate =
        InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));
    InterestRate saved = service.createInterestRate(interestRate);

    // When
    Optional<InterestRate> found = service.getInterestRateById(saved.id());

    // Then
    assertThat(found).isPresent();
    assertThat(found.get()).isEqualTo(saved);
  }

  @Test
  void shouldReturnEmptyWhenInterestRateNotFound() {
    // When
    Optional<InterestRate> found = service.getInterestRateById(999L);

    // Then
    assertThat(found).isEmpty();
  }

  @Test
  void shouldGetAllInterestRates() {
    // Given
    InterestRate rate1 =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.0"), LocalDate.of(2024, 1, 1)));
    InterestRate rate2 =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 2, 1)));

    // When
    Collection<InterestRate> allRates = service.getAllInterestRates();

    // Then
    assertThat(allRates).hasSize(2);
    assertThat(allRates).contains(rate1, rate2);
  }

  @Test
  void shouldGetCurrentInterestRate() {
    // Given
    service.createInterestRate(
        InterestRate.create(new BigDecimal("4.0"), LocalDate.of(2024, 1, 1)));
    InterestRate currentRate =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 2, 1)));

    // When
    Optional<InterestRate> found = service.getCurrentInterestRate();

    // Then
    assertThat(found).isPresent();
    assertThat(found.get()).isEqualTo(currentRate);
  }

  @Test
  void shouldReturnEmptyWhenNoCurrentInterestRate() {
    // When
    Optional<InterestRate> found = service.getCurrentInterestRate();

    // Then
    assertThat(found).isEmpty();
  }

  @Test
  void shouldGetInterestRateByDate() {
    // Given
    service.createInterestRate(
        InterestRate.create(new BigDecimal("4.0"), LocalDate.of(2024, 1, 1)));
    InterestRate rate2 =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 2, 1)));

    // When
    Optional<InterestRate> found = service.getInterestRateByDate(LocalDate.of(2024, 2, 15));

    // Then
    assertThat(found).isPresent();
    assertThat(found.get()).isEqualTo(rate2);
  }

  @Test
  void shouldGetInterestRateForExactDate() {
    // Given
    InterestRate rate =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 2, 1)));

    // When
    Optional<InterestRate> found = service.getInterestRateByDate(LocalDate.of(2024, 2, 1));

    // Then
    assertThat(found).isPresent();
    assertThat(found.get()).isEqualTo(rate);
  }

  @Test
  void shouldReturnEmptyWhenNoInterestRateForDate() {
    // When
    Optional<InterestRate> found = service.getInterestRateByDate(LocalDate.of(2023, 1, 1));

    // Then
    assertThat(found).isEmpty();
  }

  @Test
  void shouldUpdateInterestRate() {
    // Given
    InterestRate original =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.0"), LocalDate.of(2024, 1, 1)));
    InterestRate updated =
        new InterestRate(original.id(), new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    // When
    InterestRate result = service.updateInterestRate(original.id(), updated);

    // Then
    assertThat(result).isEqualTo(updated);
    assertThat(service.getInterestRateById(original.id()).get()).isEqualTo(updated);
  }

  @Test
  void shouldThrowExceptionWhenUpdatingNonExistentInterestRate() {
    // Given
    InterestRate interestRate =
        InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    // When & Then
    assertThatThrownBy(() -> service.updateInterestRate(999L, interestRate))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Interest rate with ID 999 not found");
  }

  @Test
  void shouldDeleteInterestRate() {
    // Given
    InterestRate interestRate =
        service.createInterestRate(
            InterestRate.create(new BigDecimal("4.5"), LocalDate.of(2024, 1, 1)));

    // When
    service.deleteInterestRate(interestRate.id());

    // Then
    assertThat(service.getInterestRateById(interestRate.id())).isEmpty();
  }

  @Test
  void shouldThrowExceptionWhenDeletingNonExistentInterestRate() {
    // When & Then
    assertThatThrownBy(() -> service.deleteInterestRate(999L))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Interest rate with ID 999 not found");
  }
}
