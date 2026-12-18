package com.example.pricing;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tarification d un emprunt.
 *
 * La latence simulee represente un appel couteux : sans elle, le circuit
 * breaker de book-service ne pourrait jamais s ouvrir sous charge.
 */
@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingProperties properties;

    public PricingController(PricingProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<Map<String, Object>> prix(@PathVariable Long bookId) throws InterruptedException {
        if (properties.getLatencyMs() > 0) {
            Thread.sleep(properties.getLatencyMs());
        }
        return ResponseEntity.ok(Map.of(
                "bookId", bookId,
                "price", properties.getUnitPrice(),
                "currency", "MAD"
        ));
    }
}