package nl.martinbeentjes.leaseacar.infra.persistance.customer;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, Long> {
  Optional<CustomerEntity> findByEmail(String email);

  java.util.List<CustomerEntity> findByCity(String city);
}
