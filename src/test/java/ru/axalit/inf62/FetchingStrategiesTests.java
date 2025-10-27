package ru.axalit.inf62;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import ru.axalit.inf62.domain.Author;
import ru.axalit.inf62.domain.Book;
import ru.axalit.inf62.domain.Category;
import ru.axalit.inf62.repository.AuthorRepository;
import ru.axalit.inf62.repository.BookRepository;
import ru.axalit.inf62.repository.CategoryRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class FetchingStrategiesTests {

    @Autowired
    private BookRepository bookRepository;
    @Autowired
    private AuthorRepository authorRepository;
    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    @Transactional
    public void init() {
//        categoryRepository.deleteAll();
//        authorRepository.deleteAll();
//        bookRepository.deleteAll();

        Category cat1 = new Category(null, "Научная фантастика");
        Category cat2 = new Category(null, "Фэнтези");
        Category cat3 = new Category(null, "История");
        Category cat4 = new Category(null, "Программирование");
        Category cat5 = new Category(null, "Поэзия");
        Category cat6 = new Category(null, "Детектив");
        Category cat7 = new Category(null, "Классическая литература");

        categoryRepository.saveAll(List.of(cat1, cat2, cat3, cat4, cat5, cat6, cat7));

        Author aut1 = new Author(null, "Аркадий и Борис Стругацкие");
        Author aut2 = new Author(null, "Анджей Сапковский");
        Author aut3 = new Author(null, "Лев Толстой");
        Author aut4 = new Author(null, "Александр Пушкин");
        Author aut5 = new Author(null, "Агата Кристи");
        Author aut6 = new Author(null, "Бронислав Виногродский");
        Author aut7 = new Author(null, "Михаил Булгаков");
        Author aut8 = new Author(null, "Марк Лутц");

        authorRepository.saveAll(List.of(aut1, aut2, aut3, aut4, aut5, aut6, aut7, aut8));

        Book book1 = new Book(
                null,
                "Пикник на обочине",
                LocalDate.of(1972, 1, 1),
                List.of(aut1),
                Set.of(cat1)
        );

        Book book2 = new Book(
                null,
                "Ведьмак. Последнее желание",
                LocalDate.of(1993, 5, 14),
                List.of(aut2),
                Set.of(cat2)
        );

        Book book3 = new Book(
                null,
                "Война и мир",
                LocalDate.of(1869, 1, 1),
                List.of(aut3),
                Set.of(cat7, cat3)
        );

        Book book4 = new Book(
                null,
                "Евгений Онегин",
                LocalDate.of(1833, 1, 1),
                List.of(aut4),
                Set.of(cat5, cat7)
        );

        Book book5 = new Book(
                null,
                "Убийство в Восточном экспрессе",
                LocalDate.of(1934, 1, 1),
                List.of(aut5),
                Set.of(cat6)
        );

        Book book6 = new Book(
                null,
                "Мастер и Маргарита",
                LocalDate.of(1967, 1, 1),
                List.of(aut7),
                Set.of(cat2, cat7)
        );

        Book book7 = new Book(
                null,
                "Python. К вершинам мастерства",
                LocalDate.of(2015, 7, 1),
                List.of(aut6),
                Set.of(cat4)
        );

        Book book8 = new Book(
                null,
                "Python. Полное руководство",
                LocalDate.of(2013, 8, 15),
                List.of(aut8),
                Set.of(cat4)
        );

        bookRepository.saveAll(List.of(book1, book2, book3, book4, book5, book6, book7, book8));
    }

    @Test
    void findById() {
        System.out.println("START");
        Book book = bookRepository
                .findById(1L)
                .get();

        System.out.println("book loaded " + book.getTitle());
        System.out.println("END");
    }

    @Test
    void findByQuery() {
        System.out.println("START");
        List<Book> books = bookRepository.findByTitleContains("Python");

        System.out.println("books with Python in title = " + books.size());
        System.out.println("END");
    }

    @Test
    void findByEntityGraphWithOneLink() {
        System.out.println("START");
        LocalDate date = LocalDate.of(1900, 1, 1);
        List<Book> books = bookRepository.findByPublicationDateAfter(date, PageRequest.of(0, 1));

        System.out.println("books after 1900 = " + books.size());
        System.out.println("END");
    }

    @Test
    void findByEntityGraphWithCoupleLink() {
        System.out.println("START");
        LocalDate startDate = LocalDate.of(1800, 1, 1);
        LocalDate endDate = LocalDate.of(2000, 12, 31);
        List<Book> books = bookRepository.findByPublicationDateBetween(startDate, endDate, Sort.by(Sort.Direction.ASC, "publicationDate"));

        System.out.println("books between 1800 and 2000 = " + books.size());
        System.out.println("END");
    }

    @Autowired
    EntityManagerFactory entityManagerFactory;

    @Test
    void nPlusOneProblem() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        System.out.println("START");
//        List<Book> books = entityManager.createQuery("SELECT b FROM Book b", Book.class).getResultList();
//        books.forEach(it -> {
//            it.getAuthors().size();
//            it.getCategories().size();
//        });
        bookRepository.findAll();
        System.out.println("END");
    }

    @Test
    void criteriaApi() {
        System.out.println("START");
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Book> cq = cb.createQuery(Book.class);
        Root<Book> root = cq.from(Book.class);

        // Жадная загрузка authors через fetch join
        root.fetch("authors", JoinType.LEFT);

        // Можно подгрузить также категории
        root.fetch("categories", JoinType.LEFT);

        cq.select(root).distinct(true);
        List<Book> books = entityManager.createQuery(cq).getResultList();
        System.out.println("END");
    }

    @Test
    void firstLevelCache() {
        System.out.println("START");
        Author author = authorRepository.findById(1L).get();
        Author anotherAuthor = authorRepository.findById(1L).get();

        System.out.println("END");
    }

    @Test
    void get() {
        Book book = bookRepository.findById(1L).get();
        Author author = authorRepository.findById(1L).get();
        System.out.println();
    }
}
