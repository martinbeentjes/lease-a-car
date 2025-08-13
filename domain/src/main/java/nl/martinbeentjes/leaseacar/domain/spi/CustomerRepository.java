package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.Customer;

public interface CustomerRepository {

  Long createCustomer(Customer customer);

  boolean deleteCustomer(long id);

  void updateCustomer(Customer customer);

  Optional<Customer> findById(long id);

  Optional<Customer> findByEmail(String email);

  Iterable<Customer> findByCity(String city);

  Iterable<Customer> findAll(int offset, int limit);
}
