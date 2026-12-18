package com.example.car.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarResponse {

    private Long id;
    private String brand;
    private String model;
    private String matricule;
    private ClientDto client;

    /**
     * Le client distant peut etre indisponible : l indicateur permet au
     * consommateur de distinguer un client absent d une panne de service.
     */
    private boolean clientDisponible;
}