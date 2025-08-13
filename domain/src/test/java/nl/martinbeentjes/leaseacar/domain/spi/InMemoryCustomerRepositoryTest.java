package nl.martinbeentjes.leaseacar.domain.spi;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.Address;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InMemoryCustomerRepositoryTest {

  private InMemoryCustomerRepository repository;

  private static final Address VALID_ADDRESS =
      new Address("Test Street", "1234AB", "Test City", 123);

  @BeforeEach
  void setUp() {
    repository = new InMemoryCustomerRepository();
  }

  @Test
  void shouldCreateCustomerAndReturnId() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);

    // When
    Long id = repository.createCustomer(customer);

    // Then
    assertThat(id).isEqualTo(1L);
    assertThat(repository.size()).isEqualTo(1);
  }

  @Test
  void shouldCreateMultipleCustomersWithIncrementalIds() {
    // Given
    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", VALID_ADDRESS);

    // When
    Long id1 = repository.createCustomer(customer1);
    Long id2 = repository.createCustomer(customer2);

    // Then
    assertThat(id1).isEqualTo(1L);
    assertThat(id2).isEqualTo(2L);
    assertThat(repository.size()).isEqualTo(2);
  }

  @Test
  void shouldFindCustomerById() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Long id = repository.createCustomer(customer);

    // When
    Optional<Customer> foundCustomer = repository.findById(id);

    // Then
    assertThat(foundCustomer).isPresent();
    assertThat(foundCustomer.get().id()).isEqualTo(id);
    assertThat(foundCustomer.get().name()).isEqualTo("John Doe");
    assertThat(foundCustomer.get().email()).isEqualTo("john.doe@example.com");
  }

  @Test
  void shouldReturnEmptyWhenCustomerNotFoundById() {
    // When
    Optional<Customer> customer = repository.findById(999L);

    // Then
    assertThat(customer).isEmpty();
  }

  @Test
  void shouldFindCustomerByEmail() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    repository.createCustomer(customer);

    // When
    Optional<Customer> foundCustomer = repository.findByEmail("john.doe@example.com");

    // Then
    assertThat(foundCustomer).isPresent();
    assertThat(foundCustomer.get().name()).isEqualTo("John Doe");
    assertThat(foundCustomer.get().email()).isEqualTo("john.doe@example.com");
  }

  @Test
  void shouldReturnEmptyWhenCustomerNotFoundByEmail() {
    // When
    Optional<Customer> customer = repository.findByEmail("nonexistent@example.com");

    // Then
    assertThat(customer).isEmpty();
  }

  @Test
  void shouldDeleteCustomer() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Long id = repository.createCustomer(customer);
    assertThat(repository.size()).isEqualTo(1);

    // When
    boolean deleted = repository.deleteCustomer(id);

    // Then
    assertThat(deleted).isTrue();
    assertThat(repository.size()).isEqualTo(0);
    assertThat(repository.findById(id)).isEmpty();
    assertThat(repository.findByEmail("john.doe@example.com")).isEmpty();
  }

  @Test
  void shouldReturnFalseWhenDeletingNonExistentCustomer() {
    // When
    boolean deleted = repository.deleteCustomer(999L);

    // Then
    assertThat(deleted).isFalse();
  }

  @Test
  void shouldUpdateCustomer() {
    // Given
    Customer originalCustomer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Long id = repository.createCustomer(originalCustomer);

    Customer updatedCustomer =
        new Customer(id, "Jane Doe", "jane.doe@example.com", "+31687654321", VALID_ADDRESS);

    // When
    repository.updateCustomer(updatedCustomer);

    // Then
    Optional<Customer> foundCustomer = repository.findById(id);
    assertThat(foundCustomer).isPresent();
    assertThat(foundCustomer.get().name()).isEqualTo("Jane Doe");
    assertThat(foundCustomer.get().email()).isEqualTo("jane.doe@example.com");
    assertThat(foundCustomer.get().phoneNumber()).isEqualTo("+31687654321");
  }

  @Test
  void shouldUpdateCustomerEmailAndUpdateEmailMapping() {
    // Given
    Customer originalCustomer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Long id = repository.createCustomer(originalCustomer);

    Customer updatedCustomer =
        new Customer(id, "John Doe", "john.updated@example.com", "+31612345678", VALID_ADDRESS);

    // When
    repository.updateCustomer(updatedCustomer);

    // Then
    assertThat(repository.findByEmail("john.doe@example.com")).isEmpty();
    assertThat(repository.findByEmail("john.updated@example.com")).isPresent();
  }

  @Test
  void shouldFindCustomersByCity() {
    // Given
    Address address1 = new Address("Street 1", "1234AB", "Amsterdam", 123);
    Address address2 = new Address("Street 2", "5678CD", "Rotterdam", 456);
    Address address3 = new Address("Street 3", "9012EF", "Amsterdam", 789);

    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", address1);
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", address2);
    Customer customer3 =
        new Customer(null, "Bob Johnson", "bob.johnson@example.com", "+31611111111", address3);

    repository.createCustomer(customer1);
    repository.createCustomer(customer2);
    repository.createCustomer(customer3);

    // When
    Iterable<Customer> amsterdamCustomers = repository.findByCity("Amsterdam");
    Iterable<Customer> rotterdamCustomers = repository.findByCity("Rotterdam");
    Iterable<Customer> utrechtCustomers = repository.findByCity("Utrecht");

    // Then
    assertThat(amsterdamCustomers).hasSize(2);
    assertThat(rotterdamCustomers).hasSize(1);
    assertThat(utrechtCustomers).isEmpty();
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

    repository.createCustomer(customer1);
    repository.createCustomer(customer2);
    repository.createCustomer(customer3);

    // When
    Iterable<Customer> allCustomers = repository.findAll(0, 10);
    Iterable<Customer> limitedCustomers = repository.findAll(0, 2);
    Iterable<Customer> offsetCustomers = repository.findAll(1, 2);

    // Then
    assertThat(allCustomers).hasSize(3);
    assertThat(limitedCustomers).hasSize(2);
    assertThat(offsetCustomers).hasSize(2);
  }

  @Test
  void shouldClearRepository() {
    // Given
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    repository.createCustomer(customer);
    assertThat(repository.size()).isEqualTo(1);

    // When
    repository.clear();

    // Then
    assertThat(repository.size()).isEqualTo(0);
    assertThat(repository.findById(1L)).isEmpty();
    assertThat(repository.findByEmail("john.doe@example.com")).isEmpty();
  }

  @Test
  void shouldResetIdGeneratorAfterClear() {
    // Given
    Customer customer1 =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    Long id1 = repository.createCustomer(customer1);
    assertThat(id1).isEqualTo(1L);

    // When
    repository.clear();
    Customer customer2 =
        new Customer(null, "Jane Smith", "jane.smith@example.com", "+31687654321", VALID_ADDRESS);
    Long id2 = repository.createCustomer(customer2);

    // Then
    assertThat(id2).isEqualTo(1L); // Should start from 1 again
  }
}
