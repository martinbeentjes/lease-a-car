package nl.martinbeentjes.leaseacar.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CustomerTest {

  private static final Address VALID_ADDRESS =
      new Address("Test Street", "1234AB", "Test City", 123);

  @Test
  void shouldCreateCustomerWithValidData() {
    // Given
    String name = "John Doe";
    String email = "john.doe@example.com";
    String phoneNumber = "+31612345678";

    // When
    Customer customer = new Customer(null, name, email, phoneNumber, VALID_ADDRESS);

    // Then
    assertThat(customer.name()).isEqualTo(name);
    assertThat(customer.email()).isEqualTo(email);
    assertThat(customer.phoneNumber()).isEqualTo(phoneNumber);
    assertThat(customer.address()).isEqualTo(VALID_ADDRESS);
    assertThat(customer.id()).isNull();
  }

  @Test
  void shouldCreateCustomerWithId() {
    // Given
    Customer customer =
        new Customer(1L, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);

    // When & Then
    assertThat(customer.id()).isEqualTo(1L);
  }

  @Test
  void shouldThrowExceptionWhenNameIsNull() {
    // When & Then
    assertThatThrownBy(
            () -> new Customer(null, null, "john.doe@example.com", "+31612345678", VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer name cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenNameIsBlank() {
    // When & Then
    assertThatThrownBy(
            () -> new Customer(null, "   ", "john.doe@example.com", "+31612345678", VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer name cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenEmailIsNull() {
    // When & Then
    assertThatThrownBy(() -> new Customer(null, "John Doe", null, "+31612345678", VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer email cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenEmailIsBlank() {
    // When & Then
    assertThatThrownBy(() -> new Customer(null, "John Doe", "   ", "+31612345678", VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer email cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenPhoneNumberIsNull() {
    // When & Then
    assertThatThrownBy(
            () -> new Customer(null, "John Doe", "john.doe@example.com", null, VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer phone number cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenPhoneNumberIsBlank() {
    // When & Then
    assertThatThrownBy(
            () -> new Customer(null, "John Doe", "john.doe@example.com", "   ", VALID_ADDRESS))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer phone number cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenAddressIsNull() {
    // When & Then
    assertThatThrownBy(
            () -> new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer address cannot be null");
  }

  @Test
  void shouldThrowExceptionWhenHouseNumberIsZero() {
    // Given
    Address invalidAddress = new Address("Test Street", "1234AB", "Test City", 0);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer house number must be > 0");
  }

  @Test
  void shouldThrowExceptionWhenHouseNumberIsNegative() {
    // Given
    Address invalidAddress = new Address("Test Street", "1234AB", "Test City", -1);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer house number must be > 0");
  }

  @Test
  void shouldThrowExceptionWhenPostalCodeIsNull() {
    // Given
    Address invalidAddress = new Address("Test Street", null, "Test City", 123);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer postal code cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenPostalCodeIsBlank() {
    // Given
    Address invalidAddress = new Address("Test Street", "   ", "Test City", 123);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer postal code cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenCityIsNull() {
    // Given
    Address invalidAddress = new Address("Test Street", "1234AB", null, 123);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer city cannot be blank");
  }

  @Test
  void shouldThrowExceptionWhenCityIsBlank() {
    // Given
    Address invalidAddress = new Address("Test Street", "1234AB", "   ", 123);

    // When & Then
    assertThatThrownBy(
            () ->
                new Customer(
                    null, "John Doe", "john.doe@example.com", "+31612345678", invalidAddress))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Customer city cannot be blank");
  }

  @Test
  void shouldCreateNewCustomerWithId() {
    // Given
    Customer originalCustomer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", VALID_ADDRESS);
    long newId = 42L;

    // When
    Customer customerWithId = originalCustomer.withId(newId);

    // Then
    assertThat(customerWithId.id()).isEqualTo(newId);
    assertThat(customerWithId.name()).isEqualTo(originalCustomer.name());
    assertThat(customerWithId.email()).isEqualTo(originalCustomer.email());
    assertThat(customerWithId.phoneNumber()).isEqualTo(originalCustomer.phoneNumber());
    assertThat(customerWithId.address()).isEqualTo(originalCustomer.address());

    // Original customer should remain unchanged
    assertThat(originalCustomer.id()).isNull();
  }

  @Test
  void shouldCreateCustomerWithHouseNumberAddition() {
    // Given
    Address addressWithAddition = new Address("Test Street", "1234AB", "Test City", 123, "A");

    // When
    Customer customer =
        new Customer(null, "John Doe", "john.doe@example.com", "+31612345678", addressWithAddition);

    // Then
    assertThat(customer.address().houseNumberAddition()).isEqualTo("A");
  }
}
