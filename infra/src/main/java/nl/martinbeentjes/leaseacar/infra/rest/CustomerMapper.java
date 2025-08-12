package nl.martinbeentjes.leaseacar.infra.rest;

import nl.martinbeentjes.leaseacar.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

  public Customer toDomain(CustomerDto dto) {
    if (dto == null) {
      return null;
    }

    return new Customer(
        dto.getId(),
        dto.getName(),
        dto.getEmail(),
        dto.getPhoneNumber(),
        dto.getStreet(), // Map street to address in domain
        dto.getHouseNumber(),
        dto.getPostalCode(),
        dto.getCity());
  }

  public CustomerDto toDto(Customer customer) {
    if (customer == null) {
      return null;
    }

    return new CustomerDto(
        customer.id(),
        customer.name(),
        customer.address(), // Map address to street in DTO
        customer.houseNumber(),
        customer.postalCode(),
        customer.city(),
        customer.email(),
        customer.phoneNumber());
  }
}
