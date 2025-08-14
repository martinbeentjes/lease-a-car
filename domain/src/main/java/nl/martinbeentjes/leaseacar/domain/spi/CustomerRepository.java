package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.model.Customer;

/** Repository interface for customer persistence operations. */
public interface CustomerRepository {

  /**
   * Creates a new customer in the repository.
   *
   * @param customer the customer to be created, must include valid name, email, phone number, and
   *     address
   * @return the unique ID of the newly created customer
   */
  Long createCustomer(Customer customer);

  /**
   * Deletes a customer with the specified ID from the repository.
   *
   * @param id the unique identifier of the customer to be deleted
   * @return true if the customer was successfully deleted, false otherwise
   */
  boolean deleteCustomer(long id);

  /**
   * Updates an existing customer in the repository.
   *
   * @param customer the updated customer details, must include a valid name, email, phone number,
   *     address, and match the existing customer's ID for successful updating
   */
  void updateCustomer(Customer customer);

  /**
   * Finds a customer by their unique ID.
   *
   * @param id the unique identifier of the customer to be retrieved
   * @return an Optional containing the customer if found, or an empty Optional if no customer
   *     exists with the given ID
   */
  Optional<Customer> findById(long id);

  /**
   * Finds a customer by their email address.
   *
   * @param email the email address of the customer to be retrieved, must be a non-null and
   *     non-blank string
   * @return an Optional containing the customer if found, or an empty Optional if no customer
   *     exists with the given email
   */
  Optional<Customer> findByEmail(String email);

  /**
   * Finds all customers that are located in the specified city.
   *
   * @param city the name of the city to filter customers by, must be non-null and non-blank
   * @return an iterable collection of customers located in the specified city, may be empty if no
   *     customers are found
   */
  Iterable<Customer> findByCity(String city);

  /**
   * Retrieves a paginated list of customers from the repository.
   *
   * @param offset the starting position of the first customer in the result set
   * @param limit the maximum number of customers to include in the result set
   * @return an iterable collection of customers within the specified range
   */
  Iterable<Customer> findAll(int offset, int limit);
}
