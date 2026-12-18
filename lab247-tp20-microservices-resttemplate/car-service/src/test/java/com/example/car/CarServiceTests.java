package com.example.car;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.example.car.entities.Car;
import com.example.car.exceptions.CarIntrouvableException;
import com.example.car.models.CarResponse;
import com.example.car.models.ClientDto;
import com.example.car.repositories.CarRepository;
import com.example.car.services.CarService;

/**
 * Le client distant est mocke : ces tests verifient la logique d agregation
 * et la degradation propre quand le service client ne repond pas.
 */
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "eureka.client.register-with-eureka=false",
        "eureka.client.fetch-registry=false"
})
class CarServiceTests {

    @Autowired
    private CarService service;

    @Autowired
    private CarRepository repository;

    @MockitoBean
    private RestTemplate restTemplate;

    @BeforeEach
    void vider() {
        repository.deleteAll();
    }

    private Car creer(String brand, String matricule, long clientId) {
        return repository.save(new Car(null, brand, "Modele", matricule, clientId));
    }

    @Test
    void findAll_agregeLeClientDistant() {
        creer("Dacia", "AA-111", 1L);
        when(restTemplate.getForObject(anyString(), eq(ClientDto.class)))
                .thenReturn(new ClientDto(1L, "Ali", 30f));

        List<CarResponse> reponses = service.findAll();

        assertThat(reponses).hasSize(1);
        assertThat(reponses.get(0).getBrand()).isEqualTo("Dacia");
        assertThat(reponses.get(0).getClient().getNom()).isEqualTo("Ali");
        assertThat(reponses.get(0).isClientDisponible()).isTrue();
    }

    @Test
    void findAll_resteUtilisableSiLeServiceClientEstIndisponible() {
        creer("Dacia", "BB-222", 1L);
        when(restTemplate.getForObject(anyString(), eq(ClientDto.class)))
                .thenThrow(new ResourceAccessException("service client injoignable"));

        List<CarResponse> reponses = service.findAll();

        assertThat(reponses).hasSize(1);
        assertThat(reponses.get(0).getClient()).isNull();
        assertThat(reponses.get(0).isClientDisponible()).isFalse();
    }

    @Test
    void findById_leveUneExceptionSiLaVoitureEstAbsente() {
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(CarIntrouvableException.class)
                .hasMessageContaining("999");
    }

    @Test
    void save_conserveLIdentifiantDuClientSansRelationJpa() {
        when(restTemplate.getForObject(anyString(), eq(ClientDto.class)))
                .thenReturn(new ClientDto(7L, "Amal", 28f));

        CarResponse reponse = service.save(new Car(null, "Renault", "Clio", "CC-333", 7L));

        assertThat(reponse.getId()).isNotNull();
        assertThat(reponse.getClient().getId()).isEqualTo(7L);
        assertThat(repository.findById(reponse.getId()).orElseThrow().getClientId()).isEqualTo(7L);
    }

    @Test
    void findByClient_filtreSurLIdentifiantClient() {
        creer("Dacia", "DD-444", 1L);
        creer("Renault", "EE-555", 2L);

        assertThat(service.findByClient(1L)).hasSize(1);
    }

    @Test
    void delete_supprimeLaVoiture() {
        Car car = creer("Dacia", "FF-666", 1L);

        assertThat(service.delete(car.getId())).isTrue();
        assertThat(repository.existsById(car.getId())).isFalse();
    }
}