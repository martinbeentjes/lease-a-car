package nl.martinbeentjes.leaseacar.infra.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.infra.rest.interestrate.InterestRateDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@org.springframework.context.annotation.Import(
    nl.martinbeentjes.leaseacar.infra.TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class InterestRateControllerIT {

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldCreateAndRetrieveInterestRate() throws Exception {
    // Create interest rate
    InterestRateDto createDto =
        new InterestRateDto(null, new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    String createResponse =
        mockMvc
            .perform(
                post("/v1/interest-rates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.ratePercent").value("4.5"))
            .andExpect(jsonPath("$.startDate").value("2024-01-01"))
            .andReturn()
            .getResponse()
            .getContentAsString();

    InterestRateDto created = objectMapper.readValue(createResponse, InterestRateDto.class);

    // Retrieve by ID
    mockMvc
        .perform(get("/v1/interest-rates/" + created.id()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(created.id()))
        .andExpect(jsonPath("$.ratePercent").value("4.5"))
        .andExpect(jsonPath("$.startDate").value("2024-01-01"));

    // Get current interest rate
    mockMvc
        .perform(get("/v1/interest-rates/current"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.ratePercent").value("4.5"));

    // Get by date
    mockMvc
        .perform(get("/v1/interest-rates/by-date").param("date", "2024-01-15"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.ratePercent").value("4.5"));
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldUpdateInterestRate() throws Exception {
    // Create interest rate
    InterestRateDto createDto =
        new InterestRateDto(null, new BigDecimal("4.0"), LocalDate.of(2024, 1, 1));

    String createResponse =
        mockMvc
            .perform(
                post("/v1/interest-rates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    InterestRateDto created = objectMapper.readValue(createResponse, InterestRateDto.class);

    // Update interest rate
    InterestRateDto updateDto =
        new InterestRateDto(created.id(), new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    mockMvc
        .perform(
            put("/v1/interest-rates/" + created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateDto)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.ratePercent").value("4.5"));
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldDeleteInterestRate() throws Exception {
    // Create interest rate
    InterestRateDto createDto =
        new InterestRateDto(null, new BigDecimal("4.5"), LocalDate.of(2024, 1, 1));

    String createResponse =
        mockMvc
            .perform(
                post("/v1/interest-rates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createDto)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    InterestRateDto created = objectMapper.readValue(createResponse, InterestRateDto.class);

    // Delete interest rate
    mockMvc.perform(delete("/v1/interest-rates/" + created.id())).andExpect(status().isNoContent());

    // Verify it's deleted
    mockMvc.perform(get("/v1/interest-rates/" + created.id())).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnNotFoundForNonExistentInterestRate() throws Exception {
    mockMvc.perform(get("/v1/interest-rates/999")).andExpect(status().isNotFound());
  }

  @Test
  @WithMockUser(roles = {"LEASE_AGENT"})
  void shouldReturnNotFoundForCurrentInterestRateWhenNoneExists() throws Exception {
    mockMvc.perform(get("/v1/interest-rates/current")).andExpect(status().isNotFound());
  }
}
