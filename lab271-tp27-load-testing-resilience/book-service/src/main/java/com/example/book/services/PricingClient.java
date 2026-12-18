package com.example.book.services;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.book.config.PricingProperties;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;

/**
 * Client du service de tarification, protege par Resilience4j.
 *
 * L ordre des annotations compte : @Retry entoure @CircuitBreaker de
 * l interieur, donc le retry s applique a chaque tentative et le circuit
 * breaker observe le resultat final de la sequence.
 */
@Service
@Slf4j
public class PricingClient {

    private final RestTemplate restTemplate;
    private final PricingProperties properties;

    public PricingClient(RestTemplate restTemplate, PricingProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
    }

    @Retry(name = "pricing", fallbackMethod = "prixIndisponible")
    @CircuitBreaker(name = "pricing", fallbackMethod = "prixIndisponible")
    public double fetchPrice(Long bookId) {
        Map<String, Object> reponse = restTemplate.getForObject(
                properties.getUrl() + "/" + bookId, Map.class);
        if (reponse == null || reponse.get("price") == null) {
            throw new IllegalStateException("Reponse de tarification invalide pour le livre " + bookId);
        }
        return Double.parseDouble(reponse.get("price").toString());
    }

    /**
     * Fallback commun au retry et au circuit breaker : le prix vaut 0 et
     * l emprunt continue. Un service de prix en panne ne doit pas bloquer le
     * metier principal.
     */
    private double prixIndisponible(Long bookId, Throwable erreur) {
        log.warn("Tarification indisponible pour le livre {} : {}", bookId, erreur.getMessage());
        return 0.0;
    }
}