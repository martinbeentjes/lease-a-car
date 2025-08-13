package nl.martinbeentjes.leaseacar.domain.model;

public record Car(
    Long id,
    String make,
    String model,
    String version,
    int numberOfDoors,
    int co2Emission,
    int grossPrice,
    int nettPrice,
    int horsePower) {}
