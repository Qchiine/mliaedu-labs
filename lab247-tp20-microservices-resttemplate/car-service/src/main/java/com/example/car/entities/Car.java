package com.example.car.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Voiture persistee.
 *
 * Le client n est pas une association JPA : dans une architecture
 * microservices, chaque service possede sa base. Seul l identifiant du client
 * est conserve, le reste est obtenu par appel HTTP.
 */
@Entity
@Table(name = "car")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La marque est obligatoire.")
    private String brand;

    @NotBlank(message = "Le modele est obligatoire.")
    private String model;

    @NotBlank(message = "Le matricule est obligatoire.")
    @Column(name = "matricule", unique = true)
    private String matricule;

    @NotNull(message = "L'identifiant du client est obligatoire.")
    @Column(name = "client_id")
    private Long clientId;
}