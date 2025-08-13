package nl.martinbeentjes.leaseacar.infra.rest.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.service.CustomerService;

@RestController
@RequestMapping("/v1/customers")
class CustomerController {
  private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

  private final CustomerService customerService;
  private final CustomerMapper customerMapper;

  public CustomerController(CustomerService customerService, CustomerMapper customerMapper) {
    this.customerService = customerService;
    this.customerMapper = customerMapper;
  }

  @PostMapping
  public ResponseEntity<CustomerDto> createCustomer(@RequestBody CustomerDto customerDto) {
    logger.info("Creating customer");

    try {
      Customer customer = customerMapper.toDomain(customerDto);
      long customerId = customerService.createCustomer(customer);
      Customer createdCustomer =
          new Customer(
              customerId,
              customer.name(),
              customer.email(),
              customer.phoneNumber(),
              customer.address());
      return ResponseEntity.status(HttpStatus.CREATED).body(customerMapper.toDto(createdCustomer));
    } catch (IllegalArgumentException e) {
      logger.warn("Customer creation failed: {}", e.getMessage());
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "");
    }
  }

  @RequestMapping(path = "{id}", method = RequestMethod.DELETE)
  public ResponseEntity<Void> requestString(long id) {
    customerService.deleteCustomer(id);
    return ResponseEntity.noContent().build();
  }

  @RequestMapping(path = "{id}", method = RequestMethod.PUT)
  public ResponseEntity<Void> updateCustomer(@RequestBody CustomerDto customerDto, long id) {
    Customer customer = customerMapper.toDomain(customerDto);
    customerService.updateCustomer(customer, id);
    return ResponseEntity.noContent().build();
  }
}
