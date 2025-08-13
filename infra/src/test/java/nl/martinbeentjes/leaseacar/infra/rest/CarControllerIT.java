package nl.martinbeentjes.leaseacar.infra.rest;

import static org.assertj.core.api.Assertions.assertThat;

import nl.martinbeentjes.leaseacar.infra.persistance.car.CarJpaRepository;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@ActiveProfiles("test")
class CarControllerIT {

  @LocalServerPort private int port;

  @Autowired private TestRestTemplate restTemplate;

  @Autowired private CarJpaRepository carJpaRepository;

  private String baseUrl;

  @BeforeEach
  void setUp() {
    baseUrl = "http://localhost:" + port + "/v1/cars";
    carJpaRepository.deleteAll();
  }

  @Test
  void shouldCreateCar() {
    // Given
    CarDto carDto = new CarDto();
    carDto.setMake("BMW");
    carDto.setModel("X5");
    carDto.setVersion("xDrive40i");
    carDto.setNumberOfDoors(5);
    carDto.setGrossPrice(85000.0);
    carDto.setNettPrice(75000.0);
    carDto.setHorsePower(340);

    // When
    ResponseEntity<CarDto> response = restTemplate.postForEntity(baseUrl, carDto, CarDto.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getId()).isNotNull();
    assertThat(response.getBody().getMake()).isEqualTo("BMW");
    assertThat(response.getBody().getModel()).isEqualTo("X5");
  }

  @Test
  void shouldGetCarById() {
    // Given
    CarDto carDto = createTestCar();
    ResponseEntity<CarDto> createResponse =
        restTemplate.postForEntity(baseUrl, carDto, CarDto.class);
    Long carId = createResponse.getBody().getId();

    // When
    ResponseEntity<CarDto> response =
        restTemplate.getForEntity(baseUrl + "/" + carId, CarDto.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getId()).isEqualTo(carId);
    assertThat(response.getBody().getMake()).isEqualTo("BMW");
  }

  @Test
  void shouldUpdateCar() {
    // Given
    CarDto carDto = createTestCar();
    ResponseEntity<CarDto> createResponse =
        restTemplate.postForEntity(baseUrl, carDto, CarDto.class);
    Long carId = createResponse.getBody().getId();

    CarDto updateDto = createTestCar();
    updateDto.setVersion("xDrive40i M Sport");
    updateDto.setGrossPrice(87000.0);

    // When
    HttpEntity<CarDto> requestEntity = new HttpEntity<>(updateDto);
    ResponseEntity<CarDto> response =
        restTemplate.exchange(baseUrl + "/" + carId, HttpMethod.PUT, requestEntity, CarDto.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getVersion()).isEqualTo("xDrive40i M Sport");
    assertThat(response.getBody().getGrossPrice()).isEqualTo(87000.0);
  }

  @Test
  void shouldDeleteCar() {
    // Given
    CarDto carDto = createTestCar();
    ResponseEntity<CarDto> createResponse =
        restTemplate.postForEntity(baseUrl, carDto, CarDto.class);
    Long carId = createResponse.getBody().getId();

    // When
    restTemplate.delete(baseUrl + "/" + carId);

    // Then
    ResponseEntity<CarDto> getResponse =
        restTemplate.getForEntity(baseUrl + "/" + carId, CarDto.class);
    assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
  }

  @Test
  void shouldReturnNotFoundForNonExistentCar() {
    // When
    ResponseEntity<CarDto> response = restTemplate.getForEntity(baseUrl + "/999", CarDto.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
  }

  private CarDto createTestCar() {
    CarDto carDto = new CarDto();
    carDto.setMake("BMW");
    carDto.setModel("X5");
    carDto.setVersion("xDrive40i");
    carDto.setNumberOfDoors(5);
    carDto.setGrossPrice(85000.0);
    carDto.setNettPrice(75000.0);
    carDto.setHorsePower(340);
    return carDto;
  }
}
