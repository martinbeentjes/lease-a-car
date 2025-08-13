package nl.martinbeentjes.leaseacar.domain.api.customer;

import nl.martinbeentjes.leaseacar.domain.model.Customer;

public interface CreateCustomerUseCase {
  long createCustomer(Customer customer);
}
