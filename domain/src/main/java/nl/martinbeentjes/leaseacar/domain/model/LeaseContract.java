package nl.martinbeentjes.leaseacar.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Domain model representing a lease contract between a customer and a car. */
public record LeaseContract(
    Long id,
    Customer customer,
    Car car,
    long annualMileageKm,
    long durationMonths,
    BigDecimal interestRatePercent,
    BigDecimal monthlyLeaseRate,
    LocalDate startDate,
    LocalDate endDate,
    LeaseContractStatus status) {

  /**
   * Validates the lease contract parameters.
   *
   * @throws IllegalArgumentException if any parameter is invalid
   */
  public LeaseContract {
    if (customer == null) {
      throw new IllegalArgumentException("Customer cannot be null");
    }

    if (car == null) {
      throw new IllegalArgumentException("Car cannot be null");
    }

    if (annualMileageKm <= 0) {
      throw new IllegalArgumentException("Annual mileage must be greater than 0");
    }

    if (durationMonths <= 0) {
      throw new IllegalArgumentException("Duration must be greater than 0");
    }

    if (interestRatePercent == null || interestRatePercent.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Interest rate must be non-negative");
    }

    if (monthlyLeaseRate == null || monthlyLeaseRate.compareTo(BigDecimal.ZERO) < 0) {
      throw new IllegalArgumentException("Monthly lease rate must be non-negative");
    }

    if (startDate == null) {
      throw new IllegalArgumentException("Start date cannot be null");
    }

    if (endDate == null) {
      throw new IllegalArgumentException("End date cannot be null");
    }

    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date cannot be after end date");
    }

    if (status == null) {
      throw new IllegalArgumentException("Status cannot be null");
    }
  }

  /** Creates a new lease contract with calculated end date based on start date and duration. */
  public static LeaseContract create(
      Customer customer,
      Car car,
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal monthlyLeaseRate,
      LocalDate startDate) {

    LocalDate endDate = startDate.plusMonths(durationMonths);

    return new LeaseContract(
        null,
        customer,
        car,
        annualMileageKm,
        durationMonths,
        interestRatePercent,
        monthlyLeaseRate,
        startDate,
        endDate,
        LeaseContractStatus.DRAFT);
  }

  /** Creates a copy of this lease contract with a new ID (for persistence). */
  public LeaseContract withId(Long id) {
    return new LeaseContract(
        id,
        customer,
        car,
        annualMileageKm,
        durationMonths,
        interestRatePercent,
        monthlyLeaseRate,
        startDate,
        endDate,
        status);
  }

  /** Creates a copy of this lease contract with a new status. */
  public LeaseContract withStatus(LeaseContractStatus newStatus) {
    return new LeaseContract(
        id,
        customer,
        car,
        annualMileageKm,
        durationMonths,
        interestRatePercent,
        monthlyLeaseRate,
        startDate,
        endDate,
        newStatus);
  }
}
