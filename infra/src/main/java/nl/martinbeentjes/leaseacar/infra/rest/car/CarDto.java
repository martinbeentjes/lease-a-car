package nl.martinbeentjes.leaseacar.infra.rest.car;

public class CarDto {
  private Long id;
  private String make;
  private String model;
  private String version;
  private int numberOfDoors;
  //  private int co2Emission;
  private Double grossPrice;
  private Double nettPrice;
  private int horsePower;

  // Default constructor for JSON deserialization
  public CarDto() {}

  public CarDto(
      Long id,
      String make,
      String model,
      String version,
      int numberOfDoors,
      //      int co2Emission,
      Double grossPrice,
      Double nettPrice,
      int horsePower) {
    this.id = id;
    this.make = make;
    this.model = model;
    this.version = version;
    this.numberOfDoors = numberOfDoors;
    //    this.co2Emission = co2Emission;
    this.grossPrice = grossPrice;
    this.nettPrice = nettPrice;
    this.horsePower = horsePower;
  }

  // Getters and setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getMake() {
    return make;
  }

  public void setMake(String make) {
    this.make = make;
  }

  public String getModel() {
    return model;
  }

  public void setModel(String model) {
    this.model = model;
  }

  public String getVersion() {
    return version;
  }

  public void setVersion(String version) {
    this.version = version;
  }

  public int getNumberOfDoors() {
    return numberOfDoors;
  }

  public void setNumberOfDoors(int numberOfDoors) {
    this.numberOfDoors = numberOfDoors;
  }

  //  public int getCo2Emission() {
  //    return co2Emission;
  //  }
  //
  //  public void setCo2Emission(int co2Emission) {
  //    this.co2Emission = co2Emission;
  //  }

  public Double getGrossPrice() {
    return grossPrice;
  }

  public void setGrossPrice(Double grossPrice) {
    this.grossPrice = grossPrice;
  }

  public Double getNettPrice() {
    return nettPrice;
  }

  public void setNettPrice(Double nettPrice) {
    this.nettPrice = nettPrice;
  }

  public int getHorsePower() {
    return horsePower;
  }

  public void setHorsePower(int horsePower) {
    this.horsePower = horsePower;
  }
}
