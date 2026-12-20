package com.carplatform.carexportplatform.mapper;

import com.carplatform.carexportplatform.dto.car.CarRequest;
import com.carplatform.carexportplatform.dto.car.CarResponse;
import com.carplatform.carexportplatform.entity.Car;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CarMapper {

    public Car toEntity(CarRequest carRequest) {
        String brand = carRequest.getBrand();
        String model = carRequest.getModel();
        Integer productionYear = carRequest.getProductionYear();
        Integer mileageKm = carRequest.getMileageKm();
        BigDecimal price = carRequest.getPrice();

        return new Car(brand, model, productionYear, mileageKm, price);
    }

    public CarResponse toResponse(Car car) {
        Long id = car.getId();
        String brand = car.getBrand();
        String model = car.getModel();
        Integer productionYear = car.getProductionYear();
        Integer mileageKm = car.getMileageKm();
        BigDecimal price = car.getPrice();

        return new CarResponse(id, brand, model, productionYear, mileageKm, price);
    }
}
