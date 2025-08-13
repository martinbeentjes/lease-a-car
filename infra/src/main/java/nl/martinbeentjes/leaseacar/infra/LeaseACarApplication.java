package nl.martinbeentjes.leaseacar.infra;

import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.infra.security.JwtAuthenticationFilter;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication
@ComponentScan(
    basePackages = {"nl.martinbeentjes.leaseacar"},
    includeFilters =
        @ComponentScan.Filter(value = DomainService.class, type = FilterType.ANNOTATION)
    )
public class LeaseACarApplication {

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter() {
    return new JwtAuthenticationFilter();
  }

  public static void main(String[] args) {
    SpringApplication.run(LeaseACarApplication.class, args);
  }
}
