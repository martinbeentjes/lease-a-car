package nl.martinbeentjes.leaseacar.domain.model;

/** Enum representing the status of a lease contract. */
public enum LeaseContractStatus {
  /** Contract is in draft state, not yet finalized */
  DRAFT,

  /** Contract has been finalized and is active */
  ACTIVE,

  /** Contract has been completed */
  COMPLETED,

  /** Contract has been cancelled */
  CANCELLED
}
