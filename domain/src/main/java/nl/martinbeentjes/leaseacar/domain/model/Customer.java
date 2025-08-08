package nl.martinbeentjes.leaseacar.domain.model;

public record Customer(
    String name,
    String email,
    String phoneNumber,
    String address,
    int houseNumber,
    String postalCode,
    String city) {}
