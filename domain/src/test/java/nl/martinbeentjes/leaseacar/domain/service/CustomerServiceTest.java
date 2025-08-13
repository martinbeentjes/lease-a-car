package nl.martinbeentjes.leaseacar.domain.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.exception.CustomerNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Address;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.spi.InMemoryCustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

  private CustomerService customerService;
  private InMemoryCustomerRepository repository;

  private static final Address VALID_ADDRESS =
      new Address("Test Street", "1234AB", "Test City", 123);

  @BeforeEach
  void setUp() {
    repository = new InMemoryCustomerRepository();
    customerService = new CustomerService(repository);
  }

  @Test
  void shouldCreateCustomer() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);

    // When
    long id = customerService.createCustomer(customer);

    // Then
    assertThat(id).isEqualTo(1L);
    assertThat(repository.size()).isEqualTo(1);

    Optional<Customer> savedCustomer = customerService.retrieveCustomer(id);
    assertThat(savedCustomer).isPresent();
    assertThat(savedCustomer.get().id()).isEqualTo(id);
    assertThat(savedCustomer.get().name()).isEqualTo("John Doe");
    assertThat(savedCustomer.get().email()).isEqualTo("john.doe@example.com");
  }

  @Test
  void shouldRetrieveCustomerById() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long id = customerService.createCustomer(customer);

    // When
    Optional<Customer> retrievedCustomer = customerService.retrieveCustomer(id);

    // Then
    assertThat(retrievedCustomer).isPresent();
    assertThat(retrievedCustomer.get().id()).isEqualTo(id);
    assertThat(retrievedCustomer.get().name()).isEqualTo("John Doe");
  }

  @Test
  void shouldReturnEmptyWhenCustomerNotFound() {
    // When
    Optional<Customer> customer = customerService.retrieveCustomer(999L);

    // Then
    assertThat(customer).isEmpty();
  }

  @Test
  void shouldDeleteCustomer() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long id = customerService.createCustomer(customer);
    assertThat(repository.size()).isEqualTo(1);

    // When
    boolean deleted = customerService.deleteCustomer(id);

    // Then
    assertThat(deleted).isTrue();
    assertThat(repository.size()).isEqualTo(0);
    assertThat(customerService.retrieveCustomer(id)).isEmpty();
  }

  @Test
  void shouldReturnFalseWhenDeletingNonExistentCustomer() {
    // When
    boolean deleted = customerService.deleteCustomer(999L);

    // Then
    assertThat(deleted).isFalse();
  }

  @Test
  void shouldUpdateCustomer() {
    // Given
    Customer originalCustomer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long id = customerService.createCustomer(originalCustomer);

    Customer updatedCustomer =
        new Customer(null, "Jane Doe", "jane.doe@example.com", "+31687654321", VALID_ADDRESS);

    // When
    customerService.updateCustomer(updatedCustomer, id);

    // Then
    Optional<Customer> retrievedCustomer = customerService.retrieveCustomer(id);
    assertThat(retrievedCustomer).isPresent();
    assertThat(retrievedCustomer.get().id()).isEqualTo(id);
    assertThat(retrievedCustomer.get().name()).isEqualTo("Jane Doe");
    assertThat(retrievedCustomer.get().email()).isEqualTo("jane.doe@example.com");
    assertThat(retrievedCustomer.get().phoneNumber()).isEqualTo("+31687654321");
  }

  @Test
  void shouldThrowExceptionWhenUpdatingNonExistentCustomer() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);

    // When & Then
    assertThatThrownBy(() -> customerService.updateCustomer(customer, 999L))
        .isInstanceOf(CustomerNotFoundException.class)
        .hasMessage("Customer with id 999 not found");
  }

  @Test
  void shouldThrowExceptionWhenUpdatingWithDuplicateEmail() {
    // Given
    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", VALID_ADDRESS);

    long id1 = customerService.createCustomer(customer1);
    long id2 = customerService.createCustomer(customer2);

    Customer updatedCustomer =
        new Customer(null, "John Updated", "jane.smith@example.com", "+31612345678", VALID_ADDRESS);

    // When & Then
    assertThatThrownBy(() -> customerService.updateCustomer(updatedCustomer, id1))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer with email jane.smith@example.com already exists");
  }

  @Test
  void shouldAllowUpdatingCustomerWithSameEmail() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long id = customerService.createCustomer(customer);

    Customer updatedCustomer =
        new Customer(null, "John Updated", "john.doe@example.com", "+31687654321", VALID_ADDRESS);

    // When
    customerService.updateCustomer(updatedCustomer, id);

    // Then
    Optional<Customer> retrievedCustomer = customerService.retrieveCustomer(id);
    assertThat(retrievedCustomer).isPresent();
    assertThat(retrievedCustomer.get().name()).isEqualTo("John Updated");
    assertThat(retrievedCustomer.get().email()).isEqualTo("john.doe@example.com");
    assertThat(retrievedCustomer.get().phoneNumber()).isEqualTo("+31687654321");
  }

  @Test
  void shouldFindAllCustomersWithPagination() {
    // Given
    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", VALID_ADDRESS);
    Customer customer3 =
        new Customer(null, "Bob Johnson", "bob.johnson@example.com", "+31611111111", VALID_ADDRESS);

    customerService.createCustomer(customer1);
    customerService.createCustomer(customer2);
    customerService.createCustomer(customer3);

    // When
    Iterable<Customer> allCustomers = customerService.findAllCustomers(0, 10);
    Iterable<Customer> limitedCustomers = customerService.findAllCustomers(0, 2);
    Iterable<Customer> offsetCustomers = customerService.findAllCustomers(1, 2);

    // Then
    assertThat(allCustomers).hasSize(3);
    assertThat(limitedCustomers).hasSize(2);
    assertThat(offsetCustomers).hasSize(2);
  }

  @Test
  void shouldFindAllCustomersWithEmptyResult() {
    // When
    Iterable<Customer> customers = customerService.findAllCustomers(0, 10);

    // Then
    assertThat(customers).isEmpty();
  }

  @Test
  void shouldCreateMultipleCustomersWithIncrementalIds() {
    // Given
    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", VALID_ADDRESS);
    Customer customer3 =
        new Customer(null, "Bob Johnson", "bob.johnson@example.com", "+31611111111", VALID_ADDRESS);

    // When
    long id1 = customerService.createCustomer(customer1);
    long id2 = customerService.createCustomer(customer2);
    long id3 = customerService.createCustomer(customer3);

    // Then
    assertThat(id1).isEqualTo(1L);
    assertThat(id2).isEqualTo(2L);
    assertThat(id3).isEqualTo(3L);
    assertThat(repository.size()).isEqualTo(3);
  }

  @Test
  void shouldUpdateCustomerAndPreserveId() {
    // Given
    Customer originalCustomer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long id = customerService.createCustomer(originalCustomer);

    // Create customer with different ID to test that service uses correct ID
    Customer customerWithWrongId =
        new Customer(999L, "Jane Doe", "jane.doe@example.com", "+31687654321", VALID_ADDRESS);

    // When
    customerService.updateCustomer(customerWithWrongId, id);

    // Then
    Optional<Customer> retrievedCustomer = customerService.retrieveCustomer(id);
    assertThat(retrievedCustomer).isPresent();
    assertThat(retrievedCustomer.get().id()).isEqualTo(id); // Should use the correct ID, not 999
    assertThat(retrievedCustomer.get().name()).isEqualTo("Jane Doe");
  }
}
