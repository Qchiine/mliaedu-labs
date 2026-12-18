package com.example.book.services;

/**
 * Stock epuise.
 *
 * Le controleur la traduit en 409 Conflict : c est le resultat attendu quand
 * 50 emprunts visent un stock de 10, pas une erreur a diagnostiquer.
 */
public class StockEpuiseException extends RuntimeException {

    public StockEpuiseException(Long bookId) {
        super("Stock epuise pour le livre " + bookId + ".");
    }
}