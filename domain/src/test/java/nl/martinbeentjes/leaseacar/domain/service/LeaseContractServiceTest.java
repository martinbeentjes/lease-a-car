package nl.martinbeentjes.leaseacar.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.domain.exception.LeaseContractNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Address;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryCarRepository;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryCustomerRepository;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryLeaseContractRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LeaseContractServiceTest {

  private InMemoryLeaseContractRepository leaseContractRepository;
  private InMemoryCustomerRepository customerRepository;
  private InMemoryCarRepository carRepository;
  private CustomerService customerService;
  private CarService carService;
  private LeaseContractService leaseContractService;

  private Customer testCustomer;
  private Car testCar;

  @BeforeEach
  void setUp() {
    leaseContractRepository = new InMemoryLeaseContractRepository();
    customerRepository = new InMemoryCustomerRepository();
    carRepository = new InMemoryCarRepository();

    customerService = new CustomerService(customerRepository);
    carService = new CarService(carRepository);
    leaseContractService =
        new LeaseContractService(leaseContractRepository, customerService, carService);

    // Create test data
    Address address = new Address("Main St", "1234AB", "Amsterdam", 123);
    testCustomer = new Customer(null, "John Doe", "john@example.com", "123456789", address);
    testCar = new Car(null, "BMW", "X5", "xDrive40i", 5, 85000.0, 63000.0, 340);

    // Save test data
    Long customerId = customerService.createCustomer(testCustomer);
    testCustomer = testCustomer.withId(customerId);
    testCar = carService.createCar(testCar);
  }

  @Test
  void shouldCreateLeaseContract() {
    // When
    LeaseContract result =
        leaseContractService.createLeaseContract(
            testCustomer.id(),
            testCar.id(),
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.now());

    // Then
    assertThat(result).isNotNull();
    assertThat(result.id()).isNotNull();
    assertThat(result.customer()).isEqualTo(testCustomer);
    assertThat(result.car()).isEqualTo(testCar);
    assertThat(result.annualMileageKm()).isEqualTo(45000L);
    assertThat(result.durationMonths()).isEqualTo(60L);
    assertThat(result.interestRatePercent()).isEqualTo(new BigDecimal("4.5"));
    assertThat(result.monthlyLeaseRate()).isEqualTo(new BigDecimal("239.82"));
    assertThat(result.status()).isEqualTo(LeaseContractStatus.DRAFT);
    assertThat(result.startDate()).isEqualTo(LocalDate.now());
    assertThat(result.endDate()).isEqualTo(LocalDate.now().plusMonths(60));
  }

  @Test
  void shouldThrowExceptionWhenCustomerNotFound() {
    // When & Then
    assertThatThrownBy(
            () ->
                leaseContractService.createLeaseContract(
                    999L,
                    testCar.id(),
                    45000L,
                    60L,
                    new BigDecimal("4.5"),
                    new BigDecimal("239.82"),
                    LocalDate.now()))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer with ID 999 not found");
  }

  @Test
  void shouldGetLeaseContractById() {
    // Given
    LeaseContract created =
        leaseContractService.createLeaseContract(
            testCustomer.id(),
            testCar.id(),
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.now());

    // When
    LeaseContract result = leaseContractService.getLeaseContractById(created.id());

    // Then
    assertThat(result).isEqualTo(created);
  }

  @Test
  void shouldThrowExceptionWhenLeaseContractNotFound() {
    // When & Then
    assertThatThrownBy(() -> leaseContractService.getLeaseContractById(999L))
        .isInstanceOf(LeaseContractNotFoundException.class)
        .hasMessage("Lease contract with ID 999 not found");
  }

  @Test
  void shouldUpdateLeaseContractStatus() {
    // Given
    LeaseContract created =
        leaseContractService.createLeaseContract(
            testCustomer.id(),
            testCar.id(),
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.now());

    // When
    LeaseContract result =
        leaseContractService.updateLeaseContractStatus(created.id(), LeaseContractStatus.ACTIVE);

    // Then
    assertThat(result.status()).isEqualTo(LeaseContractStatus.ACTIVE);
    assertThat(result.id()).isEqualTo(created.id());
  }

  @Test
  void shouldDeleteLeaseContract() {
    // Given
    LeaseContract created =
        leaseContractService.createLeaseContract(
            testCustomer.id(),
            testCar.id(),
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.now());

    // When
    leaseContractService.deleteLeaseContract(created.id());

    // Then
    assertThatThrownBy(() -> leaseContractService.getLeaseContractById(created.id()))
        .isInstanceOf(LeaseContractNotFoundException.class);
  }
}
