package com.carplatform.carexportplatform.controller;

import com.carplatform.carexportplatform.dto.car.CarRequest;
import com.carplatform.carexportplatform.dto.car.CarResponse;
import com.carplatform.carexportplatform.entity.Car;
import com.carplatform.carexportplatform.mapper.CarMapper;
import com.carplatform.carexportplatform.service.CarService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
public class CarController {

    private final CarService carService;
    private final CarMapper carMapper;

    public CarController(CarService carService, CarMapper carMapper) {
        this.carService = carService;
        this.carMapper = carMapper;
    }

    @PostMapping("/api/cars")
    @ResponseStatus(HttpStatus.CREATED)
    public CarResponse createCar(@Valid @RequestBody CarRequest request) {

        Car savedCar = carService.saveCar(carMapper.toEntity(request));

        return carMapper.toResponse(savedCar);
    }

    @GetMapping("/api/cars")
    public List<CarResponse> getAllCars() {
        List<CarResponse> responses = carService.getAllCars().stream()
                .map(car -> carMapper.toResponse(car))
                .toList();

        return responses;
    }

    @GetMapping("/api/cars/{id}")
    public CarResponse getCarById(@PathVariable Long id) {
        Car savedCar = carService.getCarById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Car not found"));

        return carMapper.toResponse(savedCar);
    }

    @PutMapping("/api/cars/{id}")
    public CarResponse updateCar(@PathVariable Long id, @Valid @RequestBody CarRequest request) {
        CarResponse response = carMapper.toResponse(carService.updateCar(id, carMapper.toEntity(request)));

        return response;
    }

    @DeleteMapping("/api/cars/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable Long id) {
        carService.deleteCar(id);
    }
}
