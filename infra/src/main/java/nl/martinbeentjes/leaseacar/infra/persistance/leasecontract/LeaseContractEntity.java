package nl.martinbeentjes.leaseacar.infra.persistance.leasecontract;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarEntity;
import nl.martinbeentjes.leaseacar.infra.persistance.customer.CustomerEntity;

/** JPA entity for lease contracts. */
@Entity
@Table(name = "lease_contracts")
@NamedEntityGraph(
    name = "LeaseContract.withCustomerAndCar",
    attributeNodes = {@NamedAttributeNode("customer"), @NamedAttributeNode("car")})
public class LeaseContractEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = false)
  private CustomerEntity customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "car_id", nullable = false)
  private CarEntity car;

  @Column(name = "annual_mileage_km", nullable = false)
  private Long annualMileageKm;

  @Column(name = "duration_months", nullable = false)
  private Long durationMonths;

  @Column(name = "interest_rate_percent", nullable = false, precision = 5, scale = 2)
  private BigDecimal interestRatePercent;

  @Column(name = "monthly_lease_rate", nullable = false, precision = 10, scale = 2)
  private BigDecimal monthlyLeaseRate;

  @Column(name = "start_date", nullable = false)
  private LocalDate startDate;

  @Column(name = "end_date", nullable = false)
  private LocalDate endDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status;

  // Default constructor for JPA
  protected LeaseContractEntity() {}

  public LeaseContractEntity(
      CustomerEntity customer,
      CarEntity car,
      Long annualMileageKm,
      Long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal monthlyLeaseRate,
      LocalDate startDate,
      LocalDate endDate,
      nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status) {
    this.customer = customer;
    this.car = car;
    this.annualMileageKm = annualMileageKm;
    this.durationMonths = durationMonths;
    this.interestRatePercent = interestRatePercent;
    this.monthlyLeaseRate = monthlyLeaseRate;
    this.startDate = startDate;
    this.endDate = endDate;
    this.status = status;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public CustomerEntity getCustomer() {
    return customer;
  }

  public void setCustomer(CustomerEntity customer) {
    this.customer = customer;
  }

  public CarEntity getCar() {
    return car;
  }

  public void setCar(CarEntity car) {
    this.car = car;
  }

  public Long getAnnualMileageKm() {
    return annualMileageKm;
  }

  public void setAnnualMileageKm(Long annualMileageKm) {
    this.annualMileageKm = annualMileageKm;
  }

  public Long getDurationMonths() {
    return durationMonths;
  }

  public void setDurationMonths(Long durationMonths) {
    this.durationMonths = durationMonths;
  }

  public BigDecimal getInterestRatePercent() {
    return interestRatePercent;
  }

  public void setInterestRatePercent(BigDecimal interestRatePercent) {
    this.interestRatePercent = interestRatePercent;
  }

  public BigDecimal getMonthlyLeaseRate() {
    return monthlyLeaseRate;
  }

  public void setMonthlyLeaseRate(BigDecimal monthlyLeaseRate) {
    this.monthlyLeaseRate = monthlyLeaseRate;
  }

  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }

  public LocalDate getEndDate() {
    return endDate;
  }

  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  public nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus getStatus() {
    return status;
  }

  public void setStatus(nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus status) {
    this.status = status;
  }
}
