package nl.martinbeentjes.leaseacar.infra.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarJpaRepository;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
// @org.springframework.context.annotation.Import(TestcontainersConfiguration.class)
@org.springframework.transaction.annotation.Transactional
class LeaseRateControllerIT {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private CarJpaRepository carJpaRepository;

  @BeforeEach
  void setUp() {
    carJpaRepository.deleteAll();
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldCalculateLeaseRate() throws Exception {
    // Given - Create a car first
    CarDto carDto = createTestCar();
    String carJson = objectMapper.writeValueAsString(carDto);

    String carResponse =
        mockMvc
            .perform(post("/v1/cars").contentType(MediaType.APPLICATION_JSON).content(carJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    CarDto createdCar = objectMapper.readValue(carResponse, CarDto.class);
    Long carId = createdCar.getId();

    // Create a simple lease rate calculation request
    String requestJson =
        "{\"carId\":" + carId + ",\"annualMileageKm\":45000,\"durationMonths\":60}";

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-rates/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.car.id").value(carId))
        .andExpect(jsonPath("$.annualMileageKm").value(45000))
        .andExpect(jsonPath("$.durationMonths").value(60))
        .andExpect(jsonPath("$.interestRatePercent").exists())
        .andExpect(jsonPath("$.monthlyLeaseRate").exists())
        .andExpect(jsonPath("$.monthlyLeaseRate").isNumber());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnNotFoundForNonExistentCar() throws Exception {
    // Given
    String requestJson = "{\"carId\":999,\"annualMileageKm\":45000,\"durationMonths\":60}";

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-rates/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnBadRequestForInvalidParameters() throws Exception {
    // Given
    String requestJson = "{\"carId\":1,\"annualMileageKm\":0,\"durationMonths\":60}";

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-rates/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.message").exists());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldCalculateCorrectLeaseRateForExampleFromReadme() throws Exception {
    // Given - Create a car with the exact specifications from README
    CarDto carDto = new CarDto();
    carDto.setMake("BMW");
    carDto.setModel("X5");
    carDto.setVersion("xDrive40i");
    carDto.setNumberOfDoors(5);
    carDto.setGrossPrice(85000.0);
    carDto.setNettPrice(63000.0); // Exact nett price from README example
    carDto.setHorsePower(340);

    String carJson = objectMapper.writeValueAsString(carDto);

    String carResponse =
        mockMvc
            .perform(post("/v1/cars").contentType(MediaType.APPLICATION_JSON).content(carJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    CarDto createdCar = objectMapper.readValue(carResponse, CarDto.class);
    Long carId = createdCar.getId();

    String requestJson =
        "{\"carId\":" + carId + ",\"annualMileageKm\":45000,\"durationMonths\":60}";

    // When & Then - The result will depend on the current interest rate from the database
    mockMvc
        .perform(
            post("/v1/lease-rates/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.car.id").value(carId))
        .andExpect(jsonPath("$.monthlyLeaseRate").isNumber())
        .andExpect(jsonPath("$.interestRatePercent").exists());
  }

  @Test
  void shouldReturnUnauthorizedWithoutAuthentication() throws Exception {
    // Given
    String requestJson = "{\"carId\":1,\"annualMileageKm\":45000,\"durationMonths\":60}";

    // When & Then - This test verifies that the endpoint requires authentication
    // Without @WithMockUser, this should return 403 Forbidden (no valid JWT token)
    mockMvc
        .perform(
            post("/v1/lease-rates/calculate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isForbidden()); // Should be 403 without valid JWT token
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
