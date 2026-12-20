package com.carplatform.carexportplatform.repository;

import com.carplatform.carexportplatform.entity.Car;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, Long> {
}
