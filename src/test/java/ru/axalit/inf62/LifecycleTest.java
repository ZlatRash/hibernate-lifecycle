package ru.axalit.inf62;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.axalit.inf62.domain.Author;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LifecycleTest {
    @Autowired
    private EntityManagerFactory emf;

    @Test
    public void test() {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // 1. Transient - новый объект в памяти
            Author author = new Author(null, "Булгаков");

            // 2. Persistent - связываем объект с persistence context, изменения синхронятся с БД
            em.persist(author);
            author.setFullName("Пушкин");

            // 3. Find - извлечение из базы (в том же контексте никакого запроса не будет)
            Author foundAuthor = em.find(Author.class, author.getId());
            foundAuthor.setFullName("Маяковский");  // в persistent, изменения отслеживаются

            // 4. Flush - синхронизация с БД (можно явно вызвать em.flush())
            em.flush();

            // 5. Remove - помечаем для удаления
            em.remove(author);

            // 6. Commit транзакции - изменения применяются в БД атомарно
            tx.commit();

            // EntityManager закрываем - все сущности становятся Detached
            em.close();
        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        } finally {
            if (em.isOpen())
                em.close();
        }
    }
}
