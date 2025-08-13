package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import nl.martinbeentjes.leaseacar.domain.model.Customer;

public class InMemoryCustomerRepository implements CustomerRepository {
  private final Map<Long, Customer> customers = new HashMap<>();
  private final Map<String, Long> emailToIdMap = new HashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public Long createCustomer(Customer customer) {
    long id = idGenerator.getAndIncrement();
    Customer customerWithId = customer.withId(id);
    customers.put(id, customerWithId);
    emailToIdMap.put(customer.email(), id);
    return id;
  }

  @Override
  public boolean deleteCustomer(long id) {
    Customer customer = customers.remove(id);
    if (customer != null) {
      emailToIdMap.remove(customer.email());
      return true;
    }
    return false;
  }

  @Override
  public void updateCustomer(Customer customer) {
    long id = customer.id();
    Customer existingCustomer = customers.get(id);
    if (existingCustomer != null) {
      // Remove old email mapping if email changed
      if (!existingCustomer.email().equals(customer.email())) {
        emailToIdMap.remove(existingCustomer.email());
        emailToIdMap.put(customer.email(), id);
      }
    }
    customers.put(id, customer);
  }

  @Override
  public Optional<Customer> findById(long id) {
    return Optional.ofNullable(customers.get(id));
  }

  @Override
  public Optional<Customer> findByEmail(String email) {
    Long id = emailToIdMap.get(email);
    if (id != null) {
      return Optional.ofNullable(customers.get(id));
    }
    return Optional.empty();
  }

  @Override
  public Iterable<Customer> findByCity(String city) {
    return customers.values().stream()
        .filter(customer -> customer.address().city().equals(city))
        .collect(Collectors.toList());
  }

  @Override
  public Iterable<Customer> findAll(int offset, int limit) {
    return customers.values().stream()
        .skip(offset)
        .limit(limit)
        .collect(Collectors.toList());
  }

  // Helper methods for testing
  public void clear() {
    customers.clear();
    emailToIdMap.clear();
    idGenerator.set(1);
  }

  public int size() {
    return customers.size();
  }
}
