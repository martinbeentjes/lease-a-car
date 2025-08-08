package nl.martinbeentjes.leaseacar.infra;

import nl.martinbeentjes.leaseacar.domain.DomainService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@ComponentScan(
    basePackages = {"nl.martinbeentjes.leaseacar"},
    includeFilters =
        @ComponentScan.Filter(value = DomainService.class, type = FilterType.ANNOTATION))
public class LeaseACarApplication {

  public static void main(String[] args) {
    SpringApplication.run(LeaseACarApplication.class, args);
  }
}
