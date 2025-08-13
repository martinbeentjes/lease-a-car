package nl.martinbeentjes.leaseacar.infra.rest;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.ObjectMapper;

import nl.martinbeentjes.leaseacar.infra.persistance.car.CarEntity;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarJpaRepository;
import nl.martinbeentjes.leaseacar.infra.persistance.customer.CustomerJpaRepository;
import nl.martinbeentjes.leaseacar.infra.persistance.leasecontract.LeaseContractJpaRepository;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarDto;
import nl.martinbeentjes.leaseacar.infra.rest.customer.CustomerDto;
import nl.martinbeentjes.leaseacar.infra.rest.leasecontract.CreateLeaseContractRequestDto;
import nl.martinbeentjes.leaseacar.infra.rest.leasecontract.LeaseContractResponseDto;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class LeaseContractControllerIT {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private CarJpaRepository carJpaRepository;

  @Autowired private CustomerJpaRepository customerJpaRepository;

  @Autowired private LeaseContractJpaRepository leaseContractJpaRepository;

  private CustomerDto testCustomer;
  private CarDto testCar;

  @BeforeEach
  void setUp() throws Exception {
    // Clean up test data before each test
    leaseContractJpaRepository.deleteAll();
    customerJpaRepository.deleteAll();
    carJpaRepository.deleteAll();
  }

  private void setupTestData() throws Exception {
    // Create test customer via REST API
    CustomerDto customerDto = createTestCustomer();
    String customerJson = objectMapper.writeValueAsString(customerDto);

    String customerResponse =
        mockMvc
            .perform(
                post("/v1/customers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(customerJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    testCustomer = objectMapper.readValue(customerResponse, CustomerDto.class);

    // Create test car directly via repository since we need LEASE_AGENT role for REST API
    CarDto carDto = createTestCar();
    // Create car entity directly
    var carEntity = new CarEntity();
    carEntity.setMake(carDto.getMake());
    carEntity.setModel(carDto.getModel());
    carEntity.setVersion(carDto.getVersion());
    carEntity.setNumberOfDoors(carDto.getNumberOfDoors());
    carEntity.setGrossPrice(carDto.getGrossPrice());
    carEntity.setNettPrice(carDto.getNettPrice());
    carEntity.setHorsePower(carDto.getHorsePower());
    carEntity = carJpaRepository.save(carEntity);

    // Create CarDto with the saved car's ID
    testCar = new CarDto(
        carEntity.getId(),
        carEntity.getMake(),
        carEntity.getModel(),
        carEntity.getVersion(),
        carEntity.getNumberOfDoors(),
        carEntity.getGrossPrice(),
        carEntity.getNettPrice(),
        carEntity.getHorsePower());
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldCreateLeaseContract() throws Exception {
    // Given
    setupTestData();
    CreateLeaseContractRequestDto requestDto = createTestLeaseContractRequest();
    String requestJson = objectMapper.writeValueAsString(requestDto);

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.customer.id").value(testCustomer.getId()))
        .andExpect(jsonPath("$.car.id").value(testCar.getId()))
        .andExpect(jsonPath("$.annualMileageKm").value(45000))
        .andExpect(jsonPath("$.durationMonths").value(60))
        .andExpect(jsonPath("$.interestRatePercent").value(4.5))
        .andExpect(jsonPath("$.monthlyLeaseRate").value(239.82))
        .andExpect(jsonPath("$.startDate").value("2024-01-01"))
        .andExpect(jsonPath("$.status").value("DRAFT"));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldGetLeaseContractById() throws Exception {
    // Given
    setupTestData();
    CreateLeaseContractRequestDto requestDto = createTestLeaseContractRequest();
    String requestJson = objectMapper.writeValueAsString(requestDto);

    String response =
        mockMvc
            .perform(
                post("/v1/lease-contracts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    LeaseContractResponseDto createdContract =
        objectMapper.readValue(response, LeaseContractResponseDto.class);

    // When & Then
    mockMvc
        .perform(get("/v1/lease-contracts/" + createdContract.id()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(createdContract.id()))
        .andExpect(jsonPath("$.customer.id").value(testCustomer.getId()))
        .andExpect(jsonPath("$.car.id").value(testCar.getId()));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldGetAllLeaseContracts() throws Exception {
    // Given
    setupTestData();
    createLeaseContractViaApi();
    createLeaseContractViaApi();

    // When & Then
    mockMvc
        .perform(get("/v1/lease-contracts"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldGetLeaseContractsByCustomer() throws Exception {
    // Given - Create lease contracts
    setupTestData();
    createLeaseContractViaApi();
    createLeaseContractViaApi();

    // When & Then
    mockMvc
        .perform(get("/v1/lease-contracts/customer/" + testCustomer.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].customer.id").value(testCustomer.getId()));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldGetLeaseContractsByCar() throws Exception {
    // Given - Create lease contracts
    setupTestData();
    createLeaseContractViaApi();
    createLeaseContractViaApi();

    // When & Then
    mockMvc
        .perform(get("/v1/lease-contracts/car/" + testCar.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].car.id").value(testCar.getId()));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldUpdateLeaseContractStatus() throws Exception {
    // Given - Create a lease contract first
    setupTestData();
    CreateLeaseContractRequestDto requestDto = createTestLeaseContractRequest();
    String requestJson = objectMapper.writeValueAsString(requestDto);

    String leaseContractResponse =
        mockMvc
            .perform(
                post("/v1/lease-contracts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    LeaseContractResponseDto createdLeaseContract =
        objectMapper.readValue(leaseContractResponse, LeaseContractResponseDto.class);
    Long leaseContractId = createdLeaseContract.id();

    // When & Then
    mockMvc
        .perform(
            patch("/v1/lease-contracts/" + leaseContractId + "/status").param("status", "ACTIVE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(leaseContractId))
        .andExpect(jsonPath("$.status").value("ACTIVE"));
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldDeleteLeaseContract() throws Exception {
    // Given
    setupTestData();
    CreateLeaseContractRequestDto requestDto = createTestLeaseContractRequest();
    String requestJson = objectMapper.writeValueAsString(requestDto);

    String response =
        mockMvc
            .perform(
                post("/v1/lease-contracts")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestJson))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    LeaseContractResponseDto createdContract =
        objectMapper.readValue(response, LeaseContractResponseDto.class);

    // When & Then
    mockMvc
        .perform(delete("/v1/lease-contracts/" + createdContract.id()))
        .andExpect(status().isNoContent());

    // Verify it's deleted
    mockMvc
        .perform(get("/v1/lease-contracts/" + createdContract.id()))
        .andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldReturnNotFoundForNonExistentLeaseContract() throws Exception {
    // When & Then
    mockMvc.perform(get("/v1/lease-contracts/999")).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldReturnBadRequestForInvalidCustomerId() throws Exception {
    // Given
    setupTestData();
    CreateLeaseContractRequestDto requestDto =
        new CreateLeaseContractRequestDto(
            999L,
            testCar.getId(),
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.of(2024, 1, 1));
    String requestJson = objectMapper.writeValueAsString(requestDto);

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isBadRequest());
  }

  @Test
  @WithMockUser(roles = {"BROKER"})
  void shouldReturnBadRequestForInvalidCarId() throws Exception {
    // Given
    setupTestData();
    CreateLeaseContractRequestDto requestDto =
        new CreateLeaseContractRequestDto(
            testCustomer.getId(),
            999L,
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.of(2024, 1, 1));
    String requestJson = objectMapper.writeValueAsString(requestDto);

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isNotFound());
  }

  @Test
  void shouldReturnForbiddenWithoutAuthentication() throws Exception {
    // Given
    CreateLeaseContractRequestDto requestDto =
        new CreateLeaseContractRequestDto(
            1L, // Use dummy IDs since we don't have test data
            1L,
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.of(2024, 1, 1));
    String requestJson = objectMapper.writeValueAsString(requestDto);

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isForbidden());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnForbiddenWithWrongRole() throws Exception {
    // Given
    CreateLeaseContractRequestDto requestDto =
        new CreateLeaseContractRequestDto(
            1L, // Use dummy IDs since we don't have test data
            1L,
            45000L,
            60L,
            new BigDecimal("4.5"),
            new BigDecimal("239.82"),
            LocalDate.of(2024, 1, 1));
    String requestJson = objectMapper.writeValueAsString(requestDto);

    // When & Then
    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isForbidden());
  }

  private CustomerDto createTestCustomer() {
    return new CustomerDto(
        null,
        "John Doe",
        "Main Street",
        123,
        "1234AB",
        "Amsterdam",
        "john.doe@example.com",
        "+31612345678");
  }

  private CarDto createTestCar() {
    return new CarDto(null, "BMW", "X5", "xDrive40i", 5, 85000.0, 63000.0, 340);
  }

  private CreateLeaseContractRequestDto createTestLeaseContractRequest() {
    return new CreateLeaseContractRequestDto(
        testCustomer.getId(),
        testCar.getId(),
        45000L,
        60L,
        new BigDecimal("4.5"),
        new BigDecimal("239.82"),
        LocalDate.of(2024, 1, 1));
  }

  private void createLeaseContractViaApi() throws Exception {
    CreateLeaseContractRequestDto requestDto = createTestLeaseContractRequest();
    String requestJson = objectMapper.writeValueAsString(requestDto);

    mockMvc
        .perform(
            post("/v1/lease-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
        .andExpect(status().isCreated());
  }
}
