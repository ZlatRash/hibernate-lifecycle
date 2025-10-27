package ru.axalit.inf62.example.dirtySession;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DirtyService {
    private final SessionFactory sessionFactory;
    private final EmployeeRepository employeeRepository;

    public DirtyService(SessionFactory sessionFactory, EmployeeRepository employeeRepository) {
        this.sessionFactory = sessionFactory;
        this.employeeRepository = employeeRepository;
    }

    public void dirtyDemonstrate() {
        Session session = sessionFactory.openSession();
        session.beginTransaction();

        // Загрузка сущности из базы
        Employee employee = session.get(Employee.class, 1L);

        // Изменение поля сущности — объект становится "грязным"
        employee.setName("New Name");

        // В этот момент объект "dirty" - он изменён в рамках сессии, но еще не записан в базу

        // Пока не вызван session.flush(), изменения не отражены в базе
        // session.flush(); // вызывает синхронизацию состояния сессии с базой

        session.getTransaction().commit();
        session.close();
    }

    @Transactional
    public void demonstrateFirstLevelCache(Long id) {
        Employee entity1 = employeeRepository.findById(id).orElseThrow();
        // entity1 загружена из базы и помещена в first level cache

        Employee entity2 = employeeRepository.findById(id).orElseThrow();
        // entity2 взята из first level cache, запрос к базе не выполняется

        System.out.println(entity1 == entity2); // true — один и тот же объект в памяти
    }
}
