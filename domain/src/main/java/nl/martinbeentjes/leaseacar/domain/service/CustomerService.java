package nl.martinbeentjes.leaseacar.domain.service;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.customer.CreateCustomerUseCase;
import nl.martinbeentjes.leaseacar.domain.api.customer.DeleteCustomerUseCase;
import nl.martinbeentjes.leaseacar.domain.api.customer.RetrieveCustomerUseCase;
import nl.martinbeentjes.leaseacar.domain.api.customer.UpdateCustomerUseCase;
import nl.martinbeentjes.leaseacar.domain.exception.CustomerNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.spi.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Domain service for customer operations. The service implements the CRUD use cases described by the interfaces.
 *
 *
 */
@DomainService
public class CustomerService
    implements CreateCustomerUseCase,
        DeleteCustomerUseCase,
        UpdateCustomerUseCase,
        RetrieveCustomerUseCase {
  private final CustomerRepository customerRepository;

  private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

  public CustomerService(CustomerRepository customerRepository) {
    this.customerRepository = customerRepository;
  }

  @Override
  public long createCustomer(Customer customer) {
    logger.info("Creating customer: {}", customer.name());
    return customerRepository.createCustomer(customer);
  }

  @Override
  public boolean deleteCustomer(long id) {
    logger.info("Deleting customer with id: {}", id);
    return this.customerRepository.deleteCustomer(id);
  }

  @Override
  public void updateCustomer(Customer customer, long id) {
    Customer existingCustomer = getCustomerOrThrow(id);

    // Ensure the customer ID matches
    Customer customerWithCorrectId = customer.withId(id);

    // Check if email is being changed and if it conflicts with existing customer
    if (!existingCustomer.email().equals(customer.email())) {
      Optional<Customer> customerWithEmail = customerRepository.findByEmail(customer.email());
      if (customerWithEmail.isPresent()) {
        throw new IllegalArgumentException(
            "Customer with email " + customer.email() + " already exists");
      }
    }

    customerRepository.updateCustomer(customerWithCorrectId);
    logger.info("Updated customer with id: {}", id);
  }

  @Override
  public Optional<Customer> retrieveCustomer(long id) {
    return this.customerRepository.findById(id);
  }

  @Override
  public Iterable<Customer> findAllCustomers(int offset, int limit) {
    return this.customerRepository.findAll(offset, limit);
  }

  // Helper method to get customer or throw domain exception
  private Customer getCustomerOrThrow(long id) {
    return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
  }
}
