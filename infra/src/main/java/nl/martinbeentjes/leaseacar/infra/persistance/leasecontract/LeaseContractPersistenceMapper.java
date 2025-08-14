package nl.martinbeentjes.leaseacar.infra.persistance.leasecontract;

import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;
import nl.martinbeentjes.leaseacar.infra.persistance.car.CarPersistenceMapper;
import nl.martinbeentjes.leaseacar.infra.persistance.customer.CustomerPersistenceMapper;
import org.springframework.stereotype.Component;

/** Mapper for converting between lease contract domain models and persistence entities. */
@Component
public class LeaseContractPersistenceMapper {

  private final CustomerPersistenceMapper customerPersistenceMapper;
  private final CarPersistenceMapper carPersistenceMapper;

  public LeaseContractPersistenceMapper(
      CustomerPersistenceMapper customerPersistenceMapper,
      CarPersistenceMapper carPersistenceMapper) {
    this.customerPersistenceMapper = customerPersistenceMapper;
    this.carPersistenceMapper = carPersistenceMapper;
  }

  /** Converts a domain model to a persistence entity. */
  public LeaseContractEntity toEntity(LeaseContract leaseContract) {
    if (leaseContract == null) {
      return null;
    }

    LeaseContractEntity entity =
        new LeaseContractEntity(
            customerPersistenceMapper.toEntity(leaseContract.customer()),
            carPersistenceMapper.toEntity(leaseContract.car()),
            leaseContract.annualMileageKm(),
            leaseContract.durationMonths(),
            leaseContract.interestRatePercent(),
            leaseContract.monthlyLeaseRate(),
            leaseContract.startDate(),
            leaseContract.endDate(),
            leaseContract.status());

    if (leaseContract.id() != null) {
      entity.setId(leaseContract.id());
    }

    return entity;
  }

  /** Converts a persistence entity to a domain model. */
  public LeaseContract toDomain(LeaseContractEntity entity) {
    if (entity == null) {
      return null;
    }

    return new LeaseContract(
        entity.getId(),
        customerPersistenceMapper.toDomain(entity.getCustomer()),
        carPersistenceMapper.toDomain(entity.getCar()),
        entity.getAnnualMileageKm(),
        entity.getDurationMonths(),
        entity.getInterestRatePercent(),
        entity.getMonthlyLeaseRate(),
        entity.getStartDate(),
        entity.getEndDate(),
        entity.getStatus());
  }
}
