package nl.martinbeentjes.leaseacar.domain.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import nl.martinbeentjes.leaseacar.domain.DomainService;
import nl.martinbeentjes.leaseacar.domain.api.car.GetCarUseCase;
import nl.martinbeentjes.leaseacar.domain.api.customer.RetrieveCustomerUseCase;
import nl.martinbeentjes.leaseacar.domain.api.leasecontract.CreateLeaseContractUseCase;
import nl.martinbeentjes.leaseacar.domain.api.leasecontract.DeleteLeaseContractUseCase;
import nl.martinbeentjes.leaseacar.domain.api.leasecontract.GetLeaseContractUseCase;
import nl.martinbeentjes.leaseacar.domain.api.leasecontract.UpdateLeaseContractUseCase;
import nl.martinbeentjes.leaseacar.domain.exception.LeaseContractNotFoundException;
import nl.martinbeentjes.leaseacar.domain.model.Car;
import nl.martinbeentjes.leaseacar.domain.model.Customer;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContractStatus;
import nl.martinbeentjes.leaseacar.domain.spi.LeaseContractRepository;

/** Domain service for lease contract operations. */
@DomainService
public class LeaseContractService
    implements CreateLeaseContractUseCase,
        GetLeaseContractUseCase,
        UpdateLeaseContractUseCase,
        DeleteLeaseContractUseCase {

  private final LeaseContractRepository leaseContractRepository;
  private final RetrieveCustomerUseCase retrieveCustomerUseCase;
  private final GetCarUseCase getCarUseCase;

  public LeaseContractService(
      LeaseContractRepository leaseContractRepository,
      RetrieveCustomerUseCase retrieveCustomerUseCase,
      GetCarUseCase getCarUseCase) {
    this.leaseContractRepository = leaseContractRepository;
    this.retrieveCustomerUseCase = retrieveCustomerUseCase;
    this.getCarUseCase = getCarUseCase;
  }

  @Override
  public LeaseContract createLeaseContract(
      Long customerId,
      Long carId,
      long annualMileageKm,
      long durationMonths,
      BigDecimal interestRatePercent,
      BigDecimal monthlyLeaseRate,
      LocalDate startDate) {

    // Retrieve the customer and car to ensure they exist
    Customer customer =
        retrieveCustomerUseCase
            .retrieveCustomer(customerId)
            .orElseThrow(
                () ->
                    new IllegalArgumentException("Customer with ID " + customerId + " not found"));
    Car car = getCarUseCase.getCarById(carId);

    // Create the lease contract
    LeaseContract leaseContract =
        LeaseContract.create(
            customer,
            car,
            annualMileageKm,
            durationMonths,
            interestRatePercent,
            monthlyLeaseRate,
            startDate);

    // Save and return the lease contract
    return leaseContractRepository.save(leaseContract);
  }

  @Override
  public LeaseContract getLeaseContractById(Long id) {
    return leaseContractRepository
        .findById(id)
        .orElseThrow(() -> new LeaseContractNotFoundException(id));
  }

  @Override
  public Collection<LeaseContract> getAllLeaseContracts(long offset, int limit) {
    return leaseContractRepository.findAll(offset, limit);
  }

  @Override
  public Collection<LeaseContract> getLeaseContractsByCustomerId(
      Long customerId, long offset, int limit) {
    return leaseContractRepository.findByCustomerId(customerId, offset, limit);
  }

  @Override
  public Collection<LeaseContract> getLeaseContractsByCarId(Long carId, long offset, int limit) {
    return leaseContractRepository.findByCarId(carId, offset, limit);
  }

  @Override
  public long getTotalCount() {
    return leaseContractRepository.count();
  }

  @Override
  public long getCountByCustomerId(Long customerId) {
    return leaseContractRepository.countByCustomerId(customerId);
  }

  @Override
  public long getCountByCarId(Long carId) {
    return leaseContractRepository.countByCarId(carId);
  }

  @Override
  public LeaseContract updateLeaseContractStatus(Long id, LeaseContractStatus status) {
    LeaseContract existingContract = getLeaseContractById(id);
    LeaseContract updatedContract = existingContract.withStatus(status);
    return leaseContractRepository.update(id, updatedContract);
  }

  @Override
  public LeaseContract updateLeaseContract(Long id, LeaseContract leaseContract) {
    // Ensure the lease contract exists
    getLeaseContractById(id);
    return leaseContractRepository.update(id, leaseContract);
  }

  @Override
  public void deleteLeaseContract(Long id) {
    // Ensure the lease contract exists
    getLeaseContractById(id);
    leaseContractRepository.deleteById(id);
  }
}
