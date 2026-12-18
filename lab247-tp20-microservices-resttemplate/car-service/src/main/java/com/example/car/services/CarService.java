package com.example.car.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.example.car.config.ClientServiceProperties;
import com.example.car.entities.Car;
import com.example.car.exceptions.CarIntrouvableException;
import com.example.car.models.CarResponse;
import com.example.car.models.ClientDto;
import com.example.car.repositories.CarRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class CarService {

    private final CarRepository carRepository;
    private final RestTemplate restTemplate;
    private final ClientServiceProperties clientProperties;

    public CarService(CarRepository carRepository, RestTemplate restTemplate,
                      ClientServiceProperties clientProperties) {
        this.carRepository = carRepository;
        this.restTemplate = restTemplate;
        this.clientProperties = clientProperties;
    }

    @Transactional(readOnly = true)
    public List<CarResponse> findAll() {
        return carRepository.findAll().stream().map(this::mapToCarResponse).toList();
    }

    @Transactional(readOnly = true)
    public CarResponse findById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new CarIntrouvableException(id));
        return mapToCarResponse(car);
    }

    public CarResponse save(Car car) {
        car.setId(null);
        return mapToCarResponse(carRepository.save(car));
    }

    public boolean delete(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new CarIntrouvableException(id));
        carRepository.delete(car);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Car> findByClient(Long clientId) {
        return carRepository.findByClientId(clientId);
    }

    /**
     * Le client est récupéré par appel HTTP. Une panne du service client ne
     * doit pas faire échouer la lecture des voitures : le DTO reste null et
     * l indicateur signale la dégradation au consommateur.
     */
    private CarResponse mapToCarResponse(Car car) {
        ClientDto client = null;
        try {
            client = restTemplate.getForObject(
                    clientProperties.getBaseUrl() + "/" + car.getClientId(),
                    ClientDto.class);
        } catch (RestClientException erreur) {
            log.warn("Service client indisponible pour le client {} : {}",
                    car.getClientId(), erreur.getMessage());
        }

        return CarResponse.builder()
                .id(car.getId())
                .brand(car.getBrand())
                .model(car.getModel())
                .matricule(car.getMatricule())
                .client(client)
                .clientDisponible(client != null)
                .build();
    }
}