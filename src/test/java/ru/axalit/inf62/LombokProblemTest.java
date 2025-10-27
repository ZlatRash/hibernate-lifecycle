package ru.axalit.inf62;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.util.Assert;
import ru.axalit.inf62.lombokProblems.InlineTestEntity;
import ru.axalit.inf62.lombokProblems.TestEntity;
import ru.axalit.inf62.lombokProblems.TestEntityRepository;

import java.util.HashSet;
import java.util.Set;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class LombokProblemTest {
    @Autowired
    TestEntityRepository testEntityRepository;

    @Test
    public void equalsAndHashCodeProblem() {
        TestEntity testEntity = new TestEntity();
        Set<TestEntity> set = new HashSet<>();

        set.add(testEntity);
        testEntityRepository.save(testEntity);

        Assert.isTrue(set.contains(testEntity), "Entity not found in the set");
    }

    @Test
    public void toStringProblem() {
        TestEntity testEntity = new TestEntity();
        InlineTestEntity inlineTestEntity = new InlineTestEntity();
        testEntity.getArray().add(inlineTestEntity);
        inlineTestEntity.setTestEntity(testEntity);
        testEntityRepository.save(testEntity);
        System.out.println(testEntity);
    }
}
