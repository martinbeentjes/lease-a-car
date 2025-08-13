package nl.martinbeentjes.leaseacar.infra.persistance.car;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CarJpaRepository extends JpaRepository<CarEntity, Long> {}
