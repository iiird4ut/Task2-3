import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VotingMethodFactoryTest {

    @Test
    public void testCreateEachMethod() {
        assertEquals(
                MajorityMethod.class,
                VotingMethodFactory.create("Относительное большинство").getClass()
        );
        assertEquals(
                TwoRoundMethod.class,
                VotingMethodFactory.create("Два тура").getClass()
        );
        assertEquals(
                BordaMethod.class,
                VotingMethodFactory.create("Борда").getClass()
        );
        assertEquals(
                CondorcetMethod.class,
                VotingMethodFactory.create("Кондорсе").getClass()
        );
        assertEquals(
                STVMethod.class,
                VotingMethodFactory.create("STV").getClass()
        );
    }

    @Test
    public void testMethodNames() {
        assertEquals(
                List.of(
                        "Относительное большинство",
                        "Два тура",
                        "Борда",
                        "Кондорсе",
                        "STV"
                ),
                VotingMethodFactory.getMethodNames()
        );
    }

    @Test
    public void testMethodNamesAreCopied() {
        VotingMethodFactory.getMethodNames().clear();

        assertEquals(5, VotingMethodFactory.getMethodNames().size());
    }

    @Test
    public void testEveryNameCreatesMethod() {
        for (String name : VotingMethodFactory.getMethodNames()) {
            assertNotNull(VotingMethodFactory.create(name));
        }
    }

    @Test
    public void testCreateReturnsNewObjects() {
        assertNotSame(
                VotingMethodFactory.create("Борда"),
                VotingMethodFactory.create("Борда")
        );
    }

    @Test
    public void testUnknownMethod() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VotingMethodFactory.create("Неизвестный")
        );
    }

    @Test
    public void testNullMethodName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VotingMethodFactory.create(null)
        );
    }

    @Test
    public void testComparisonUsesFactoryNames() {
        assertEquals(
                VotingMethodFactory.getMethodNames(),
                new VotingComparison().getMethodNames()
        );
    }
}
