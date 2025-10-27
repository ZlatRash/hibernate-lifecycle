package ru.axalit.inf62;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import ru.axalit.inf62.example.transactionalPropogation.OuterService;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TransactionalTest {
    @Autowired
    private OuterService outerService;

    @Test
    public void test() {
        outerService.testRequired();
        outerService.testRequiresNew();
    }
}
