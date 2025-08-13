package nl.martinbeentjes.leaseacar.infra.persistance.car;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "cars")
public class CarEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id = null;

  @NotBlank private String make;

  @NotBlank private String model;

  @NotBlank private String version;

  @Min(1)
  private int numberOfDoors;

  @Min(0)
  private int co2Emission;

  @Min(0)
  private int grossPrice;

  @Min(0)
  private int nettPrice;

  @Min(1)
  private int horsePower;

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

  public int getCo2Emission() {
    return co2Emission;
  }

  public void setCo2Emission(int co2Emission) {
    this.co2Emission = co2Emission;
  }

  public int getGrossPrice() {
    return grossPrice;
  }

  public void setGrossPrice(int grossPrice) {
    this.grossPrice = grossPrice;
  }

  public int getNettPrice() {
    return nettPrice;
  }

  public void setNettPrice(int nettPrice) {
    this.nettPrice = nettPrice;
  }

  public int getHorsePower() {
    return horsePower;
  }

  public void setHorsePower(int horsePower) {
    this.horsePower = horsePower;
  }
}
