package nl.martinbeentjes.leaseacar.infra.persistance.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customers")
public class CustomerEntity {
  @Column
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @Column(nullable = false)
  String name;

  @Column(nullable = false)
  String address;

  @Column(nullable = false)
  int houseNumber;

  @Column(nullable = false)
  String postalCode;

  @Column(nullable = false)
  String city;

  @Column(nullable = false)
  String email;

  @Column(nullable = false)
  String phoneNumber;

  public CustomerEntity(
      Long id,
      String name,
      String address,
      int houseNumber,
      String postalCode,
      String city,
      String email,
      String phoneNumber) {
    this.id = id;
    this.name = name;
    this.address = address;
    this.houseNumber = houseNumber;
    this.postalCode = postalCode;
    this.city = city;
    this.email = email;
    this.phoneNumber = phoneNumber;
  }

  public CustomerEntity() {}

  // Getter methods
  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getAddress() {
    return address;
  }

  public int getHouseNumber() {
    return houseNumber;
  }

  public String getPostalCode() {
    return postalCode;
  }

  public String getCity() {
    return city;
  }

  public String getEmail() {
    return email;
  }

  public String getPhoneNumber() {
    return phoneNumber;
  }
}
