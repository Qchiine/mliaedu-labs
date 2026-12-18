package com.example.car.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Vue du client distante.
 *
 * Ce n est pas une entite JPA : c est le DTO renvoye par le service client,
 * deserialise par RestTemplate.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientDto {

    private Long id;
    private String nom;
    private Float age;
}