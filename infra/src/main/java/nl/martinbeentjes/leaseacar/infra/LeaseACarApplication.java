package nl.martinbeentjes.leaseacar.infra;

import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarEntity;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarJpaRepository;
import nl.martinbeentjes.leaseacar.infra.security.JwtAuthenticationFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.io.ClassPathResource;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

@SpringBootApplication
@ComponentScan(
    basePackages = {"nl.martinbeentjes.leaseacar"},
    includeFilters =
        @ComponentScan.Filter(value = DomainService.class, type = FilterType.ANNOTATION))
public class LeaseACarApplication {

    private static final Logger logger = LoggerFactory.getLogger(LeaseACarApplication.class);

    @Autowired
    private CarJpaRepository carJpaRepository;

    @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter() {
    return new JwtAuthenticationFilter();
  }

  public static void main(String[] args) {
    SpringApplication.run(LeaseACarApplication.class, args);
  }

    @Bean
    public CommandLineRunner loadTestData() {
        return args -> {
            logger.info("Loading test data");
            carJpaRepository.deleteAll();

            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.getDefault());
            symbols.setDecimalSeparator(',');
            DecimalFormat decimalFormat = new DecimalFormat("#.##", symbols);

            try (BufferedReader reader = new BufferedReader(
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

                    logger.info("Saving car {}", car);

                    carJpaRepository.save(car);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to load test data", e);
            }
        };
    }


}
