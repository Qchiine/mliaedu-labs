package com.example.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import com.example.book.services.PricingClient;

/**
 * Verifie le repli quand le service de tarification ne repond pas.
 *
 * Le nombre exact de tentatives depend de la configuration Resilience4j et de
 * l ordre des annotations : ces tests verifient le resultat observable, pas un
 * compteur d appels interne.
 */
@SpringBootTest
@ActiveProfiles("test")
class PricingFallbackTests {

    @Autowired
    private PricingClient pricingClient;

    @MockBean
    private RestTemplate restTemplate;

    @Test
    void lePrixEstUtiliseQuandLeServiceRepond() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenReturn(Map.of("bookId", 1, "price", 12.5, "currency", "MAD"));

        double prix = pricingClient.fetchPrice(1L);

        assertThat(prix).isEqualTo(12.5);
    }

    @Test
    void lePrixVautZeroQuandLeServiceEstIndisponible() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenThrow(new ResourceAccessException("pricing down"));

        double prix = pricingClient.fetchPrice(2L);

        assertThat(prix).isZero();
    }

    @Test
    void uneReponseSansPrixEstTraiteeCommeUnePanne() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenReturn(Map.of("bookId", 3));

        double prix = pricingClient.fetchPrice(3L);

        assertThat(prix).isZero();
    }
}