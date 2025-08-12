package nl.martinbeentjes.leaseacar.domain.api.customer;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.Customer;

public interface RetrieveCustomerUseCase {
  Optional<Customer> retrieveCustomer(long id);

  Iterable<Customer> findAllCustomers(int offset, int limit);
}
