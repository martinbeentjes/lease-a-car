package nl.martinbeentjes.leaseacar.infra.rest.leasecontract;

import jakarta.validation.Valid;
import java.util.Collection;
import java.util.stream.Collectors;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus;
import nl.martinbeentjes.leaseacar.domain.service.LeaseContractService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for lease contract operations. */
@RestController
@RequestMapping("/v1/lease-contracts")
public class LeaseContractController {

  private final LeaseContractService leaseContractService;
  private final LeaseContractMapper leaseContractMapper;

  public LeaseContractController(
      LeaseContractService leaseContractService, LeaseContractMapper leaseContractMapper) {
    this.leaseContractService = leaseContractService;
    this.leaseContractMapper = leaseContractMapper;
  }

  /** Creates a new lease contract. */
  @PostMapping
  public ResponseEntity<LeaseContractResponseDto> createLeaseContract(
      @Valid @RequestBody CreateLeaseContractRequestDto request) {

    var parameters = leaseContractMapper.toCreateParameters(request);
    LeaseContract leaseContract =
        leaseContractService.createLeaseContract(
            parameters.customerId(),
            parameters.carId(),
            parameters.annualMileageKm(),
            parameters.durationMonths(),
            parameters.interestRatePercent(),
            parameters.monthlyLeaseRate(),
            parameters.startDate());

    LeaseContractResponseDto response = leaseContractMapper.toDto(leaseContract);
    return ResponseEntity.created(java.net.URI.create("/v1/lease-contracts/" + response.id()))
        .body(response);
  }

  /** Gets a lease contract by ID. */
  @GetMapping("/{id}")
  public ResponseEntity<LeaseContractResponseDto> getLeaseContract(@PathVariable Long id) {
    LeaseContract leaseContract = leaseContractService.getLeaseContractById(id);
    LeaseContractResponseDto response = leaseContractMapper.toDto(leaseContract);
    return ResponseEntity.ok(response);
  }

  /** Gets all lease contracts with pagination. */
  @GetMapping
  public ResponseEntity<Collection<LeaseContractResponseDto>> getAllLeaseContracts(
      @RequestParam(defaultValue = "0") long offset, @RequestParam(defaultValue = "10") int limit) {

    Collection<LeaseContract> leaseContracts =
        leaseContractService.getAllLeaseContracts(offset, limit);
    Collection<LeaseContractResponseDto> response =
        leaseContracts.stream().map(leaseContractMapper::toDto).collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }

  /** Gets all lease contracts for a specific customer. */
  @GetMapping("/customer/{customerId}")
  public ResponseEntity<Collection<LeaseContractResponseDto>> getLeaseContractsByCustomer(
      @PathVariable Long customerId,
      @RequestParam(defaultValue = "0") long offset,
      @RequestParam(defaultValue = "10") int limit) {

    Collection<LeaseContract> leaseContracts =
        leaseContractService.getLeaseContractsByCustomerId(customerId, offset, limit);
    Collection<LeaseContractResponseDto> response =
        leaseContracts.stream().map(leaseContractMapper::toDto).collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }

  /** Gets all lease contracts for a specific car. */
  @GetMapping("/car/{carId}")
  public ResponseEntity<Collection<LeaseContractResponseDto>> getLeaseContractsByCar(
      @PathVariable Long carId,
      @RequestParam(defaultValue = "0") long offset,
      @RequestParam(defaultValue = "10") int limit) {

    Collection<LeaseContract> leaseContracts =
        leaseContractService.getLeaseContractsByCarId(carId, offset, limit);
    Collection<LeaseContractResponseDto> response =
        leaseContracts.stream().map(leaseContractMapper::toDto).collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }

  /** Updates the status of a lease contract. */
  @PatchMapping("/{id}/status")
  public ResponseEntity<LeaseContractResponseDto> updateLeaseContractStatus(
      @PathVariable Long id, @RequestParam LeaseContractStatus status) {

    LeaseContract leaseContract = leaseContractService.updateLeaseContractStatus(id, status);
    LeaseContractResponseDto response = leaseContractMapper.toDto(leaseContract);
    return ResponseEntity.ok(response);
  }

  /** Deletes a lease contract. */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteLeaseContract(@PathVariable Long id) {
    leaseContractService.deleteLeaseContract(id);
    return ResponseEntity.noContent().build();
  }
}
