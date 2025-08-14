package nl.martinbeentjes.leaseacar.infra.persistance.customer;

import nl.martinbeentjes.leaseacar.domain.model.Address;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerPersistenceMapper {

  public CustomerEntity toEntity(Customer customer) {
    if (customer == null) {
      return null;
    }

    return new CustomerEntity(
        customer.id(),
        customer.name(),
        customer.address().street(),
        customer.address().houseNumber(),
        customer.address().postalCode(),
        customer.address().city(),
        customer.email(),
        customer.phoneNumber());
  }

  public Customer toDomain(CustomerEntity entity) {
    if (entity == null) {
      return null;
    }

    return new Customer(
        entity.getId(),
        entity.getName(),
        entity.getEmail(),
        entity.getPhoneNumber(),
        new Address(
            entity.getAddress(),
            entity.getPostalCode(),
            entity.getCity(),
            entity.getHouseNumber()));
  }
}
