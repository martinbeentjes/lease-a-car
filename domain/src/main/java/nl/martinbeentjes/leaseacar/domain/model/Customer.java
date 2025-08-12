package nl.martinbeentjes.leaseacar.domain.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record Customer(
    Long id, String name, @Email String email, String phoneNumber, Address address) {

  public Customer {
    validateCustomer(
        name, email, phoneNumber, address);
  }

  private static void validateCustomer(
      String name,
      String email,
      String phoneNumber,
      Address address) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Customer name cannot be blank");
    }

    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException("Customer email cannot be blank");
    }

    if (phoneNumber == null || phoneNumber.isBlank()) {
      throw new IllegalArgumentException("Customer phone number cannot be blank");
    }

    if (address == null ) {
      throw new IllegalArgumentException("Customer address cannot be null");
    }

    if (address.houseNumber() <= 0) {
      throw new IllegalArgumentException("Customer house number must be > 0");
    }

    if (address.postalCode() == null || address.postalCode().isBlank()) {
      throw new IllegalArgumentException("Customer postal code cannot be blank");
    }

    if (address.city() == null || address.city().isBlank()) {
      throw new IllegalArgumentException("Customer city cannot be blank");
    }
  }

  public Customer withId(long newId) {
    return new Customer(newId, name, email, phoneNumber, address);
  }
}
