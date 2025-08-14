package nl.martinbeentjes.leaseacar.infra.rest.interestrate;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.CreateInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.DeleteInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.GetInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.api.interestrate.UpdateInterestRateUseCase;
import nl.martinbeentjes.leaseacar.domain.model.InterestRate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/interest-rates")
public class InterestRateController {

  private final CreateInterestRateUseCase createInterestRateUseCase;
  private final GetInterestRateUseCase getInterestRateUseCase;
  private final UpdateInterestRateUseCase updateInterestRateUseCase;
  private final DeleteInterestRateUseCase deleteInterestRateUseCase;
  private final InterestRateMapper interestRateMapper;

  public InterestRateController(
      CreateInterestRateUseCase createInterestRateUseCase,
      GetInterestRateUseCase getInterestRateUseCase,
      UpdateInterestRateUseCase updateInterestRateUseCase,
      DeleteInterestRateUseCase deleteInterestRateUseCase,
      InterestRateMapper interestRateMapper) {
    this.createInterestRateUseCase = createInterestRateUseCase;
    this.getInterestRateUseCase = getInterestRateUseCase;
    this.updateInterestRateUseCase = updateInterestRateUseCase;
    this.deleteInterestRateUseCase = deleteInterestRateUseCase;
    this.interestRateMapper = interestRateMapper;
  }

  @GetMapping
  ResponseEntity<Collection<InterestRateDto>> getAllInterestRates() {
    Collection<InterestRate> interestRates = getInterestRateUseCase.getAllInterestRates();
    Collection<InterestRateDto> dtos =
        interestRates.stream().map(interestRateMapper::toDto).toList();
    return ResponseEntity.ok(dtos);
  }

  @GetMapping("/{id}")
  ResponseEntity<InterestRateDto> getInterestRateById(@PathVariable Long id) {
    Optional<InterestRate> interestRate = getInterestRateUseCase.getInterestRateById(id);
    return interestRate
        .map(ir -> ResponseEntity.ok(interestRateMapper.toDto(ir)))
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/current")
  ResponseEntity<InterestRateDto> getCurrentInterestRate() {
    Optional<InterestRate> currentRate = getInterestRateUseCase.getCurrentInterestRate();
    return currentRate
        .map(ir -> ResponseEntity.ok(interestRateMapper.toDto(ir)))
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping("/by-date")
  ResponseEntity<InterestRateDto> getInterestRateByDate(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
    Optional<InterestRate> interestRate = getInterestRateUseCase.getInterestRateByDate(date);
    return interestRate
        .map(ir -> ResponseEntity.ok(interestRateMapper.toDto(ir)))
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  ResponseEntity<InterestRateDto> createInterestRate(
      @RequestBody @Valid InterestRateDto interestRateDto) {
    InterestRate interestRate = interestRateMapper.toDomain(interestRateDto);
    InterestRate createdInterestRate = createInterestRateUseCase.createInterestRate(interestRate);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(interestRateMapper.toDto(createdInterestRate));
  }

  @PutMapping("/{id}")
  ResponseEntity<InterestRateDto> updateInterestRate(
      @PathVariable Long id, @RequestBody InterestRateDto interestRateDto) {
    InterestRate interestRate = interestRateMapper.toDomain(interestRateDto);
    InterestRate updatedInterestRate =
        updateInterestRateUseCase.updateInterestRate(id, interestRate);
    return ResponseEntity.ok(interestRateMapper.toDto(updatedInterestRate));
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> deleteInterestRate(@PathVariable Long id) {
    deleteInterestRateUseCase.deleteInterestRate(id);
    return ResponseEntity.noContent().build();
  }
}
