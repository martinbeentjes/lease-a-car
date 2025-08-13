package nl.martinbeentjes.leaseacar.infra.persistance.car;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CarJpaRepository extends JpaRepository<CarEntity, Long> {}
