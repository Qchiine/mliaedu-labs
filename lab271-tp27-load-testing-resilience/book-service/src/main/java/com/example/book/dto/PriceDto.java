package com.example.book.dto;

import java.util.Map;

/**
 * Prix renvoye par le service de tarification.
 */
public record PriceDto(Long bookId, Double price, String currency) {

    public static PriceDto from(Map<String, Object> payload) {
        Object id = payload.get("bookId");
        Object price = payload.get("price");
        return new PriceDto(
                id == null ? null : Long.valueOf(id.toString()),
                price == null ? null : Double.valueOf(price.toString()),
                payload.get("currency") == null ? null : payload.get("currency").toString()
        );
    }
}