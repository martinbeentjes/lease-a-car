package nl.martinbeentjes.leaseacar.infra.persistance.customer;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.spi.CustomerRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepositoryAdapter implements CustomerRepository {

  private final CustomerJpaRepository customerJpaRepository;
  private final CustomerPersistenceMapper mapper;

  public CustomerRepositoryAdapter(
      CustomerJpaRepository customerJpaRepository, CustomerPersistenceMapper mapper) {
    this.customerJpaRepository = customerJpaRepository;
    this.mapper = mapper;
  }

  @Override
  public Long createCustomer(Customer customer) {
    CustomerEntity entity = mapper.toEntity(customer);
    CustomerEntity savedEntity = customerJpaRepository.save(entity);
    return savedEntity.id;
  }

  @Override
  public boolean deleteCustomer(long id) {
    if (customerJpaRepository.existsById(id)) {
      customerJpaRepository.deleteById(id);
      return true;
    }
    return false;
  }

  @Override
  public void updateCustomer(Customer customer) {
    if (customerJpaRepository.existsById(customer.id())) {
      CustomerEntity entity = mapper.toEntity(customer);
      customerJpaRepository.save(entity);
    }
  }

  @Override
  public Optional<Customer> findById(long id) {
    return customerJpaRepository.findById(id).map(mapper::toDomain);
  }

  @Override
  public Optional<Customer> findByEmail(String email) {
    return customerJpaRepository.findByEmail(email).map(mapper::toDomain);
  }

  @Override
  public Iterable<Customer> findByCity(String city) {
    return customerJpaRepository.findByCity(city).stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public Iterable<Customer> findAll(int offset, int limit) {
    PageRequest pageRequest = PageRequest.of(offset / limit, limit);
    return StreamSupport.stream(customerJpaRepository.findAll(pageRequest).spliterator(), false)
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }
}
