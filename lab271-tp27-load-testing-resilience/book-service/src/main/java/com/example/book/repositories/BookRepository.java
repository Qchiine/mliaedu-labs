package com.example.book.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.book.entities.Book;

import jakarta.persistence.LockModeType;

public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Lecture verrouillante de la ligne.
     *
     * SELECT ... FOR UPDATE : tant que la transaction n est pas terminee, les
     * autres instances attendent. Sans ce verrou, deux emprunts simultanes
     * peuvent lire le meme stock et le decrementer deux fois depuis la meme
     * valeur, ce qui produit un stock fausse voire negatif.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);
}