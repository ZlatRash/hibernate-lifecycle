package ru.axalit.inf62.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.axalit.inf62.domain.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}