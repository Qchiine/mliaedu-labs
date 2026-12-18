package com.example.car.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * URL du service client, externalisee dans la configuration.
 *
 * La coder en dur dans le service rendrait tout changement d environnement
 * impossible sans recompilation.
 */
@ConfigurationProperties(prefix = "client.service")
@Getter
@Setter
public class ClientServiceProperties {

    private String baseUrl = "http://SERVICE-CLIENT/api/client";
}