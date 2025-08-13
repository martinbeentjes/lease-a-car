package nl.martinbeentjes.leaseacar.infra.rest.customer;

import nl.martinbeentjes.leaseacar.domain.model.Address;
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
        new Address(
            dto.getStreet(), // Map street to address in domain
            dto.getPostalCode(),
            dto.getCity(),
            dto.getHouseNumber()));
  }

  public CustomerDto toDto(Customer customer) {
    if (customer == null) {
      return null;
    }

    return new CustomerDto(
        customer.id(),
        customer.name(),
        customer.address().street(), // Map address to street in DTO
        customer.address().houseNumber(),
        customer.address().postalCode(),
        customer.address().city(),
        customer.email(),
        customer.phoneNumber());
  }
}
