package nl.martinbeentjes.leaseacar.domain.spi;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import nl.martinbeentjes.leaseacar.domain.model.LeaseContract;

/** In-memory implementation of LeaseContractRepository for testing purposes. */
public class InMemoryLeaseContractRepository implements LeaseContractRepository {

  private final Map<Long, LeaseContract> leaseContracts = new HashMap<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public LeaseContract save(LeaseContract leaseContract) {
    if (leaseContract.id() == null) {
      // New lease contract
      Long newId = idGenerator.getAndIncrement();
      LeaseContract savedContract = leaseContract.withId(newId);
      leaseContracts.put(newId, savedContract);
      return savedContract;
    } else {
      // Update existing lease contract
      leaseContracts.put(leaseContract.id(), leaseContract);
      return leaseContract;
    }
  }

  @Override
  public Optional<LeaseContract> findById(Long id) {
    return Optional.ofNullable(leaseContracts.get(id));
  }

  @Override
  public Collection<LeaseContract> findAll(long offset, int limit) {
    return leaseContracts.values().stream().skip(offset).limit(limit).collect(Collectors.toList());
  }

  @Override
  public Collection<LeaseContract> findByCustomerId(Long customerId, long offset, int limit) {
    return leaseContracts.values().stream()
        .filter(contract -> contract.customer().id().equals(customerId))
        .skip(offset)
        .limit(limit)
        .collect(Collectors.toList());
  }

  @Override
  public Collection<LeaseContract> findByCarId(Long carId, long offset, int limit) {
    return leaseContracts.values().stream()
        .filter(contract -> contract.car().id().equals(carId))
        .skip(offset)
        .limit(limit)
        .collect(Collectors.toList());
  }

  @Override
  public LeaseContract update(Long id, LeaseContract leaseContract) {
    if (!leaseContracts.containsKey(id)) {
      throw new IllegalArgumentException("Lease contract with ID " + id + " not found");
    }
    leaseContracts.put(id, leaseContract);
    return leaseContract;
  }

  @Override
  public void deleteById(Long id) {
    if (!leaseContracts.containsKey(id)) {
      throw new IllegalArgumentException("Lease contract with ID " + id + " not found");
    }
    leaseContracts.remove(id);
  }

  @Override
  public long count() {
    return leaseContracts.size();
  }

  @Override
  public long countByCustomerId(Long customerId) {
    return leaseContracts.values().stream()
        .filter(contract -> contract.customer().id().equals(customerId))
        .count();
  }

  @Override
  public long countByCarId(Long carId) {
    return leaseContracts.values().stream()
        .filter(contract -> contract.car().id().equals(carId))
        .count();
  }

  /** Clears all lease contracts (for testing). */
  public void clear() {
    leaseContracts.clear();
    idGenerator.set(1);
  }

  /** Returns the number of lease contracts (for testing). */
  public int size() {
    return leaseContracts.size();
  }
}
