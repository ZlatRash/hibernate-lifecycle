package ru.axalit.inf62.example.transactionalPropogation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InnerService {
    @Transactional
    public void innerRequired() {
        System.out.println("Inner REQUIRED Connection:");
        printConnectionHash();
    }

    @PersistenceContext
    private EntityManager entityManager;

    private void printConnectionHash() {
        Session session = entityManager.unwrap(Session.class);
        session.doWork(connection -> System.out.println(System.identityHashCode(connection)));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void outer() {
        inner();
    }

    @Transactional
    public void inner() {

    }
}