package com.example.book.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.book.dto.BorrowResponse;
import com.example.book.dto.BookRequest;
import com.example.book.entities.Book;
import com.example.book.repositories.BookRepository;

/**
 * Metier des emprunts.
 *
 * La transaction couvre la lecture verrouillee, le decrement et la lecture du
 * prix : le verrou est ainsi tenu le moins longtemps possible tout en restant
 * suffisant pour serialiser les emprunts concurrents sur un meme livre.
 */
@Service
public class BookService {

    private final BookRepository repository;
    private final PricingClient pricingClient;

    public BookService(BookRepository repository, PricingClient pricingClient) {
        this.repository = repository;
        this.pricingClient = pricingClient;
    }

    @Transactional(readOnly = true)
    public java.util.List<Book> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BookIntrouvableException(id));
    }

    @Transactional
    public Book create(BookRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setStock(request.stock() == null ? 0 : request.stock());
        return repository.save(book);
    }

    /**
     * Emprunt transactionnel.
     *
     * Le prix est lu a l interieur de la transaction mais son indisponibilite
     * n annule pas l emprunt : le fallback renvoie 0.0.
     */
    @Transactional
    public BorrowResponse borrow(Long bookId) {
        Book book = repository.findByIdForUpdate(bookId)
                .orElseThrow(() -> new BookIntrouvableException(bookId));

        if (book.getStock() == null || book.getStock() <= 0) {
            throw new StockEpuiseException(bookId);
        }

        book.setStock(book.getStock() - 1);
        repository.save(book);

        double price = pricingClient.fetchPrice(bookId);

        return new BorrowResponse(book.getId(), book.getTitle(), book.getStock(), price,
                price > 0 ? "pricing" : "fallback");
    }
}