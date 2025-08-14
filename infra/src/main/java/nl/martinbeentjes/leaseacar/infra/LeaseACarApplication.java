package nl.martinbeentjes.leaseacar.infra;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarEntity;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarJpaRepository;
import nl.martinbeentjes.leaseacar.infra.security.JwtAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;

/**
 * The bootstrapping class to run the Lease-a-Car application. We add a component scan to include
 * the domain services. By using a customer annotation we strip out any Spring Boot infra code from
 * the domain package.
 */
@SpringBootApplication
@ComponentScan(
    basePackages = {"nl.martinbeentjes.leaseacar"},
    includeFilters =
        @ComponentScan.Filter(value = DomainService.class, type = FilterType.ANNOTATION))
public class LeaseACarApplication {

  private static final Logger logger = LoggerFactory.getLogger(LeaseACarApplication.class);

  private final CarJpaRepository carJpaRepository;

  public LeaseACarApplication(CarJpaRepository carJpaRepository) {
    this.carJpaRepository = carJpaRepository;
  }

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter() {
    return new JwtAuthenticationFilter();
  }

  public static void main(String[] args) {
    SpringApplication.run(LeaseACarApplication.class, args);
  }

  /**
   * Loads test data into the database. This is not efficient, we might want to improve this by
   * adding an initial migration that loads the data
   *
   * @return
   */
  @Bean
  @Profile("!test")
  public CommandLineRunner loadTestData() {
    return args -> {
      logger.info("Checking if test data needs to be loaded");

      // Only load test data if the database is empty
      if (carJpaRepository.count() > 0) {
        logger.info("Database already contains data, skipping test data load");
        return;
      }

      logger.info("Loading test data");
      carJpaRepository.deleteAll();

      DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
      symbols.setDecimalSeparator(',');
      DecimalFormat decimalFormat = new DecimalFormat("#.##", symbols);

      try (BufferedReader reader =
          new BufferedReader(
              new InputStreamReader(
                  new ClassPathResource("testdata.csv").getInputStream(),
                  StandardCharsets.UTF_8))) {

        String line;
        boolean firstLine = true;
        while ((line = reader.readLine()) != null) {
          if (firstLine) {
            firstLine = false;
            continue;
          }

          String[] data = line.split(";");
          CarEntity car = new CarEntity();
          car.setMake(data[0]);
          car.setModel(data[1]);
          car.setVersion(data[2]);
          car.setNumberOfDoors(Integer.parseInt(data[3]));
          car.setGrossPrice(decimalFormat.parse(data[4]).doubleValue());
          car.setNettPrice(decimalFormat.parse(data[5]).doubleValue());
          car.setHorsePower(Integer.parseInt(data[6]));

          logger.info("Saving car {}", car);

          carJpaRepository.save(car);
        }

        logger.info("Test data loaded successfully");
      } catch (Exception e) {
        throw new RuntimeException("Failed to load test data", e);
      }
    };
  }
}
