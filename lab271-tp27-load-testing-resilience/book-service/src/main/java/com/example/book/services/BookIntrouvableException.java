package com.example.book.services;

public class BookIntrouvableException extends RuntimeException {

    public BookIntrouvableException(Long id) {
        super("Livre " + id + " introuvable.");
    }
}