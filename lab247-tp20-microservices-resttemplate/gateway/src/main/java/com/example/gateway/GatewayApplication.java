package com.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Passerelle reactive.
 *
 * Les routes sont deduites du registre Eureka : aucune adresse de service
 * n est codee en dur. L URL publique prend la forme /NOM-SERVICE/chemin.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}