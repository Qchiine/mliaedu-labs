package com.example.car.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.car.entities.Car;
import com.example.car.exceptions.CarIntrouvableException;
import com.example.car.models.CarResponse;
import com.example.car.services.CarService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/car")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public List<CarResponse> findAll() {
        return carService.findAll();
    }

    @GetMapping("/{id}")
    public CarResponse findById(@PathVariable Long id) {
        return carService.findById(id);
    }

    @GetMapping("/client/{clientId}")
    public List<Car> findByClient(@PathVariable Long clientId) {
        return carService.findByClient(clientId);
    }

    @PostMapping
    public ResponseEntity<CarResponse> save(@RequestBody @Valid Car car) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carService.save(car));
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return carService.delete(id);
    }

    @ExceptionHandler(CarIntrouvableException.class)
    public ResponseEntity<String> carIntrouvable(CarIntrouvableException erreur) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erreur.getMessage());
    }
}