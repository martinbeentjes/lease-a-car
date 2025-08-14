package nl.martinbeentjes.leaseacar.infra.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
 import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

@Import(nl.martinbeentjes.leaseacar.infra.TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@org.springframework.transaction.annotation.Transactional
class CarControllerIT {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private CarJpaRepository carJpaRepository;

  @BeforeEach
  void setUp() {
    carJpaRepository.deleteAll();
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldCreateCar() throws Exception {
    // Given
    CarDto carDto = createTestCar();
    String carJson = objectMapper.writeValueAsString(carDto);

    // When & Then
    mockMvc
        .perform(post("/v1/cars").contentType(MediaType.APPLICATION_JSON).content(carJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.make").value("BMW"))
        .andExpect(jsonPath("$.model").value("X5"));
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldGetCarById() throws Exception {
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

    // When & Then
    mockMvc
        .perform(get("/v1/cars/" + carId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(carId))
        .andExpect(jsonPath("$.make").value("BMW"))
        .andExpect(jsonPath("$.model").value("X5"));
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldUpdateCar() throws Exception {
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

    // Create update DTO
    CarDto updateDto = createTestCar();
    updateDto.setVersion("xDrive40i M Sport");
    updateDto.setGrossPrice(87000.0);
    String updateJson = objectMapper.writeValueAsString(updateDto);

    // When & Then
    mockMvc
        .perform(
            put("/v1/cars/" + carId).contentType(MediaType.APPLICATION_JSON).content(updateJson))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.version").value("xDrive40i M Sport"))
        .andExpect(jsonPath("$.grossPrice").value(87000.0));
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldDeleteCar() throws Exception {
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

    // When & Then
    mockMvc.perform(delete("/v1/cars/" + carId)).andExpect(status().isNoContent());

    // Verify car is deleted
    mockMvc.perform(get("/v1/cars/" + carId)).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnNotFoundForNonExistentCar() throws Exception {
    // When & Then
    mockMvc.perform(get("/v1/cars/999")).andExpect(status().isNotFound());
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
