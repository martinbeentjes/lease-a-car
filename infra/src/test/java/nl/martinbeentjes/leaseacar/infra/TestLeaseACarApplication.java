package nl.martinbeentjes.leaseacar.infra;

import org.springframework.boot.SpringApplication;

public class TestLeaseACarApplication {
  public static void main(String[] args) {
    SpringApplication
        .from(nl.martinbeentjes.leaseacar.infra.LeaseACarApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(args);
  }
}
