package com.carplatform.carexportplatform.dto.car;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CarRequest {

    public CarRequest() {
    }

    public CarRequest(String brand, String model, Integer productionYear, Integer mileageKm, BigDecimal price) {

        this.brand = brand;
        this.model = model;
        this.productionYear = productionYear;
        this.mileageKm = mileageKm;
        this.price = price;
    }

    @NotBlank
    private String brand;

    @NotBlank
    private String model;

    @NotNull
    @Min(1900)
    private Integer productionYear;

    @NotNull
    @Min(0)
    private Integer mileageKm;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal price;



    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getProductionYear() {
        return productionYear;
    }

    public void setProductionYear(Integer productionYear) {
        this.productionYear = productionYear;
    }

    public Integer getMileageKm() {
        return mileageKm;
    }

    public void setMileageKm(Integer mileageKm) {
        this.mileageKm = mileageKm;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
