package com.example.book.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.book.dto.BorrowResponse;
import com.example.book.dto.BookRequest;
import com.example.book.entities.Book;
import com.example.book.services.BookIntrouvableException;
import com.example.book.services.BookService;
import com.example.book.services.StockEpuiseException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> findAll() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public Book findById(@PathVariable Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody @Valid BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(request));
    }

    @PostMapping("/{id}/borrow")
    public BorrowResponse borrow(@PathVariable Long id) {
        return bookService.borrow(id);
    }

    @ExceptionHandler(StockEpuiseException.class)
    public ResponseEntity<String> stockEpuise(StockEpuiseException erreur) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erreur.getMessage());
    }

    @ExceptionHandler(BookIntrouvableException.class)
    public ResponseEntity<String> livreIntrouvable(BookIntrouvableException erreur) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(erreur.getMessage());
    }
}