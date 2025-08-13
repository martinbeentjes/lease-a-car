package nl.martinbeentjes.leaseacar.infra.rest.customer;

public class CustomerDto {
  private Long id;
  private String name;
  private String street;
  private int houseNumber;
  private String postalCode;
  private String city;
  private String email;
  private String phoneNumber;

  // Default constructor for JSON deserialization
  public CustomerDto() {}

  public CustomerDto(
      Long id,
      String name,
      String street,
      int houseNumber,
      String postalCode,
      String city,
      String email,
      String phoneNumber) {
    this.id = id;
    this.name = name;
    this.street = street;
    this.houseNumber = houseNumber;
    this.postalCode = postalCode;
    this.city = city;
    this.email = email;
    this.phoneNumber = phoneNumber;
  }

  // Getters and setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getStreet() {
    return street;
  }

  public void setStreet(String street) {
    this.street = street;
  }

  public int getHouseNumber() {
    return houseNumber;
  }

  public void setHouseNumber(int houseNumber) {
    this.houseNumber = houseNumber;
  }

  public String getPostalCode() {
    return postalCode;
  }

  public void setPostalCode(String postalCode) {
    this.postalCode = postalCode;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getPhoneNumber() {
    return phoneNumber;
  }

  public void setPhoneNumber(String phoneNumber) {
    this.phoneNumber = phoneNumber;
  }
}
