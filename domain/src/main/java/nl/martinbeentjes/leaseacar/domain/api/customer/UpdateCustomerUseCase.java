package nl.martinbeentjes.leaseacar.domain.api.customer;

import nl.martinbeentjes.leaseacar.domain.model.Customer;

public interface UpdateCustomerUseCase {
  void updateCustomer(Customer customer, long id);
}
