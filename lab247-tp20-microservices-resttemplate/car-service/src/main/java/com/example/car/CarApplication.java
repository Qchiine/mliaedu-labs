package com.example.car;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import com.example.car.config.ClientServiceProperties;

@SpringBootApplication
@EnableDiscoveryClient
@EnableConfigurationProperties(ClientServiceProperties.class)
public class CarApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarApplication.class, args);
    }

    /**
     * Client HTTP vers le service client.
     *
     * Les timeouts evitent qu un service distant lent bloque toute la chaine.
     * L URL de configuration pointe deja vers la Gateway : elle ne doit pas
     * etre interceptee par le load balancer, sinon il chercherait un service
     * nomme "localhost" dans Eureka.
     */
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(5000);
        return new RestTemplate(factory);
    }
}