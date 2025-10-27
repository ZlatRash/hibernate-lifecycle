package ru.axalit.inf62.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.axalit.inf62.domain.Book;

import java.time.LocalDate;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContains(String title);

    @EntityGraph("Book.authors")
    List<Book> findByPublicationDateAfter(LocalDate date, Pageable pageable);

    @EntityGraph("Book.authors-categories")
    List<Book> findByPublicationDateBetween(LocalDate startDate, LocalDate endDate, Sort sort);

    @EntityGraph("Book.authors-categories")
    List<Book> findAll();
}