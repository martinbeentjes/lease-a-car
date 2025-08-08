package nl.martinbeentjes.leaseacar.domain.model;

public record Car(
    String make,
    String model,
    String version,
    int numberOfDoors,
    int co2Emission,
    int grossPrice,
    int nettPrice,
    int horsePower) {}
