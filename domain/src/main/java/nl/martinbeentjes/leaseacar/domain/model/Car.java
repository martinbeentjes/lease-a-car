package nl.martinbeentjes.leaseacar.domain.model;

public record Car(
    Long id,
    String make,
    String model,
    String version,
    int numberOfDoors,
    //    int co2Emission,
    Double grossPrice,
    Double nettPrice,
    int horsePower) {}
