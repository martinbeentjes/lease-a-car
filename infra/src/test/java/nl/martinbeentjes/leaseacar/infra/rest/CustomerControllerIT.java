package nl.martinbeentjes.leaseacar.infra.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.martinbeentjes.leaseacar.infra.rest.customer.CustomerDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@Import(nl.martinbeentjes.leaseacar.infra.TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Transactional
class CustomerControllerIT {
  @WithMockUser(
      username = "admin",
      roles = {"ADMIN"})
  @Test
  void shouldCreateCustomer(@Autowired MockMvc mvc, @Autowired ObjectMapper objectMapper)
      throws Exception {
    CustomerDto customerDto =
        new CustomerDto(
            null,
            "John Doe",
            "Apple Street",
            15,
            "1234AB",
            "Apple City",
            "john.doe@hello.email",
            "+31612345678");
    String content = objectMapper.writeValueAsString(customerDto);
    mvc.perform(
            post("/v1/customers/create").contentType(MediaType.APPLICATION_JSON).content(content))
        .andExpect(status().isForbidden());
  }
}
