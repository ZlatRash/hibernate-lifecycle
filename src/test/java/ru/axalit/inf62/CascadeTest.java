package ru.axalit.inf62;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.axalit.inf62.cascade.Customer;
import ru.axalit.inf62.cascade.CustomerRepository;
import ru.axalit.inf62.cascade.Order;
import ru.axalit.inf62.cascade.OrderRepository;

import java.util.List;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CascadeTest {
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    public void persistOrAll() {
        // cascade = PERSIST или ALL автоматически сохранит все заказы
        Customer customer = new Customer();
        customer.setUsername("customer_name");
        Order order1 = new Order();
        Order order2 = new Order();
        order1.setCustomer(customer);
        order2.setCustomer(customer);
        customer.getOrders().add(order1);
        customer.getOrders().add(order2);
//        Customer customer = new Customer(new HashSet<>(Set.of(order1, order2)));
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        entityManager.persist(customer);
        entityManager.persist(order1);
        entityManager.persist(order2);

        entityManager.getTransaction().commit();
        entityManager.flush();
//        customerRepository.save(customer);
    }

    @Test
//    @Transactional
    public void mergeOrAll() {
        // cascade = MERGE или ALL после изменения дочерних, вызов customerRepository.save(customer) обновит их
        Customer customer = customerRepository.findById(1L).get();
        Order order = customer.getOrders().stream().toList().get(0);
        order.setStatus("SHIPPED");
//        customerRepository.save(customer);

        customerRepository.flush();
    }

    @Test
    public void removeOrAll() {
        customerRepository.deleteById(1L);
    }

    @AfterEach
    public void findAll() {
        List<Customer> customers = customerRepository.findAll();
        List<Order> orders = orderRepository.findAll();

        System.out.println();
    }
}
