package ru.axalit.inf62.example.lifecycle;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Service;


@Service
public class Lifecycle {
    private final EntityManagerFactory entityManagerFactory;
    private final SessionFactory sessionFactory;

    public Lifecycle(EntityManagerFactory entityManagerFactory, SessionFactory sessionFactory) {
        this.entityManagerFactory = entityManagerFactory;
        this.sessionFactory = sessionFactory;
    }

    // Жизненный цикл и транзакции через JPA (EntityManager)
    public void lifecycleJPA() {
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            // 1. Transient - новый объект в памяти
            Cat cat = new Cat("Barsik", "pink");

            // 2. Persistent - связываем объект с persistence context, изменения синхронятся с БД
            em.persist(cat);
            cat.setName("Garfield");

            // 3. Find - извлечение из базы (в том же контексте никакого запроса не будет)
            Cat foundCat = em.find(Cat.class, cat.getId());
            foundCat.setColor("orange");  // в persistent, изменения отслеживаются

            // 4. Flush - синхронизация с БД (можно явно вызвать em.flush())
            em.flush();

            // 5. Remove - помечаем для удаления
            em.remove(cat);

            // 6. Commit транзакции - изменения применяются в БД атомарно
            tx.commit();

            // EntityManager закрываем - все сущности становятся Detached
            em.close();

            // Detached - изменения не отслеживаются, надо сделать merge для сохранения
            cat.setColor("black");
            EntityManager em2 = entityManagerFactory.createEntityManager();
            em2.getTransaction().begin();
            Cat managedCat = em2.merge(cat);
            em2.getTransaction().commit();
            em2.close();

        } catch (Exception e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        } finally {
            if (em.isOpen())
                em.close();
        }
    }

    // Жизненный цикл и транзакции через Hibernate (Session)
    public void lifecycleHibernate() {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();

        try {
            // 1. Transient
            Cat cat = new Cat("Barsik", "pink");

            // 2. Persistent
            session.persist(cat);
            cat.setName("Garfield");

            // 3. Получение по id (find аналог)
            Cat foundCat = session.get(Cat.class, cat.getId());
            foundCat.setColor("orange");

            // 4. Flush - синхрониизация с базой (flush вызывается автоматически, можно вызвать явно)
            session.flush();

            // 5. Удаление
            session.remove(cat);

            // 6. Commit - фиксация изменений
            tx.commit();

            // Закрытие сессии - объекты становятся Detached
            session.close();

            // Detached - изменения не отслеживаются
            cat.setColor("black");

            // Возвращение в persistent
            Session newSession = sessionFactory.openSession();
            Transaction newTx = newSession.beginTransaction();
            Cat managedCat = newSession.merge(cat);
            newTx.commit();
            newSession.close();

        } catch (Exception e) {
            if (tx != null)
                tx.rollback();
            throw e;
        } finally {
            if (session.isOpen())
                session.close();
        }
    }

    @PersistenceContext
    private EntityManager entityManager;

    public void fromEmToSession() {
        // Преобразуем EntityManager в Hibernate Session
        Session session = entityManager.unwrap(Session.class);
    }
}