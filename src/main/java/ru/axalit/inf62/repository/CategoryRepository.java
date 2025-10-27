package ru.axalit.inf62.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.axalit.inf62.domain.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}