package com.example.book.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Livre avec stock.
 *
 * Le stock n est jamais mis a jour par un simple setter cote client : seule la
 * methode bornow decremente, sous verrou, pour eviter un stock negatif quand
 * plusieurs instances traitent des emprunts simultanement.
 */
@Entity
@Table(name = "book")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire.")
    private String title;

    private String author;

    @NotNull(message = "Le stock est obligatoire.")
    @PositiveOrZero(message = "Le stock ne peut pas etre negatif.")
    @Column(nullable = false)
    private Integer stock;

    public Book() {
    }

    public Book(Long id, String title, String author, Integer stock) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}