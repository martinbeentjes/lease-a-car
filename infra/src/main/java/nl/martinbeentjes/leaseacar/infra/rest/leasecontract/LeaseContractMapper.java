package nl.martinbeentjes.leaseacar.infra.rest.leasecontract;

import java.math.BigDecimal;
import java.time.LocalDate;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.infra.rest.car.CarMapper;
import nl.martinbeentjes.leaseacar.infra.rest.customer.CustomerMapper;
import org.springframework.stereotype.Component;

/** Mapper for converting between lease contract DTOs and domain models. */
@Component
public class LeaseContractMapper {

  private final CustomerMapper customerMapper;
  private final CarMapper carMapper;

  public LeaseContractMapper(CustomerMapper customerMapper, CarMapper carMapper) {
    this.customerMapper = customerMapper;
    this.carMapper = carMapper;
  }

  /** Converts a domain lease contract to a response DTO. */
  public LeaseContractResponseDto toDto(LeaseContract leaseContract) {
    return new LeaseContractResponseDto(
        leaseContract.id(),
        customerMapper.toDto(leaseContract.customer()),
        carMapper.toDto(leaseContract.car()),
        leaseContract.annualMileageKm(),
        leaseContract.durationMonths(),
        leaseContract.interestRatePercent(),
        leaseContract.monthlyLeaseRate(),
        leaseContract.startDate(),
        leaseContract.endDate(),
        leaseContract.status());
  }

  /** Converts a create request DTO to domain parameters for creating a lease contract. */
  public CreateLeaseContractParameters toCreateParameters(CreateLeaseContractRequestDto dto) {
    return new CreateLeaseContractParameters(
        dto.customerId(),
        dto.carId(),
        dto.annualMileageKm(),
        dto.durationMonths(),
        dto.interestRatePercent(),
        dto.monthlyLeaseRate(),
        dto.startDate());
  }

  /** Parameters for creating a lease contract. */
  public record CreateLeaseContractParameters(
      Long customerId,
      Long carId,
      Long annualMileageKm,
      Long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal monthlyLeaseRate,
      LocalDate startDate) {}
}
