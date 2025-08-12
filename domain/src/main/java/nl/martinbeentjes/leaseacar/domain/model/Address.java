package nl.martinbeentjes.leaseacar.domain.model;

import jakarta.validation.constraints.NotBlank;

public record Address(
    @NotBlank String street,
    @NotBlank String postalCode,
    @NotBlank String city,
    int houseNumber,
    String houseNumberAddition) {
  public Address(
          String street, String postalCode, String city, int houseNumber, String houseNumberAddition) {
    this.street = street;
    this.postalCode = postalCode;
    this.city = city;
    this.houseNumber = houseNumber;
    this.houseNumberAddition = houseNumberAddition;
  }

  public Address(String street, String postalCode, String city, int houseNumber) {
    this(street, postalCode, city, houseNumber, null);
  }

  @Override
  public String street() {
    return street;
  }

  @Override
  public String postalCode() {
    return postalCode;
  }

  @Override
  public String city() {
    return city;
  }
}
