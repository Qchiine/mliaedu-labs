package com.example.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.example.book.dto.BookRequest;
import com.example.book.entities.Book;
import com.example.book.repositories.BookRepository;
import com.example.book.services.BookService;
import com.example.book.services.PricingClient;
import com.example.book.services.StockEpuiseException;

/**
 * Tests de concurrence : un vrai pool de threads et une vraie base, car un
 * mock ne peut pas prouver le comportement d un verrou.
 */
@SpringBootTest
@ActiveProfiles("test")
class BookConcurrencyTests {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookRepository repository;

    @MockBean
    private PricingClient pricingClient;

    @BeforeEach
    void vider() {
        repository.deleteAll();
        when(pricingClient.fetchPrice(anyLong())).thenReturn(12.5);
    }

    @Test
    void unEmpruntDecrementeLeStockDeUn() {
        Book livre = bookService.create(new BookRequest("Test", "Demo", 3));

        var reponse = bookService.borrow(livre.getId());

        assertThat(reponse.stockLeft()).isEqualTo(2);
        assertThat(repository.findById(livre.getId()).orElseThrow().getStock()).isEqualTo(2);
    }

    @Test
    void unStockEpuiseRenvoie409() {
        Book livre = bookService.create(new BookRequest("Epuise", "Demo", 0));

        org.junit.jupiter.api.Assertions.assertThrows(StockEpuiseException.class,
                () -> bookService.borrow(livre.getId()));
    }

    /**
     * 30 threads pour un stock de 5 : exactement 5 succes, les autres en
     * stock epuise, et le stock final vaut 0 (jamais negatif).
     */
    @Test
    void leStockNeDevientJamaisNegatifSousConcurrence() throws Exception {
        Book livre = bookService.create(new BookRequest("Concurrence", "Demo", 5));
        int threads = 30;

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch depart = new CountDownLatch(1);
        AtomicInteger succes = new AtomicInteger();
        AtomicInteger refuses = new AtomicInteger();

        for (int i = 0; i < threads; i += 1) {
            pool.submit(() -> {
                try {
                    depart.await();
                    bookService.borrow(livre.getId());
                    succes.incrementAndGet();
                } catch (StockEpuiseException epuise) {
                    refuses.incrementAndGet();
                } catch (InterruptedException interruption) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        depart.countDown();
        pool.shutdown();
        boolean termine = pool.awaitTermination(60, TimeUnit.SECONDS);

        assertThat(termine).isTrue();
        assertThat(succes.get()).isEqualTo(5);
        assertThat(refuses.get()).isEqualTo(threads - 5);

        int stockFinal = repository.findById(livre.getId()).orElseThrow().getStock();
        assertThat(stockFinal).isZero();
        assertThat(stockFinal).isNotNegative();
    }

    @Test
    void lesLivresSontListesDansLOrdreDeCreation() {
        bookService.create(new BookRequest("Premier", "A", 1));
        bookService.create(new BookRequest("Second", "B", 2));

        List<Book> livres = bookService.findAll();

        assertThat(livres).hasSize(2);
        assertThat(livres).extracting(Book::getTitle).containsExactly("Premier", "Second");
    }
}