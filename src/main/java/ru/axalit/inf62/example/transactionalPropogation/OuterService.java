package ru.axalit.inf62.example.transactionalPropogation;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OuterService {

    private final InnerService innerService;

    @Autowired
    public OuterService(InnerService innerService) {
        this.innerService = innerService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void testRequiresNew() {
        System.out.println("Outer REQUIRES_NEW Connection:");
        printConnectionHash();

        // Вызов через прокси другого Spring бина
        innerService.innerRequired();
        System.out.println();
    }

    @Transactional(propagation = Propagation.REQUIRED)
    public void testRequired() {
        System.out.println("Outer REQUIRED Connection:");
        printConnectionHash();

        // Вызов через прокси другого Spring бина
        innerService.innerRequired();
    }

    @PersistenceContext
    private EntityManager entityManager;

    private void printConnectionHash() {
        Session session = entityManager.unwrap(Session.class);
        session.doWork(connection -> System.out.println(System.identityHashCode(connection)));
    }
}