package com.example.book.dto;

/**
 * Reponse d un emprunt.
 *
 * price vaut 0.0 quand le service de tarification est indisponible : le
 * fallback garantit que l emprunt reste possible, l information de prix
 * etant simplement manquante.
 */
public record BorrowResponse(Long bookId, String title, int stockLeft, double price, String source) {
}