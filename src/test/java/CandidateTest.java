import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CandidateTest {

    @Test
    public void testCandidateCreation() {
        Candidate candidate = new Candidate("Александр");

        assertEquals("Александр", candidate.getName());
    }

    @Test
    public void testEmptyCandidateName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Candidate("")
        );
    }

    @Test
    public void testNullCandidateName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Candidate(null)
        );
    }

    @Test
    public void testCandidateNameWithSpaces() {
        Candidate candidate = new Candidate("  Мария  ");

        assertEquals("Мария", candidate.getName());
    }

    @Test
    public void testEqualsByName() {
        assertEquals(new Candidate("Иван"), new Candidate(" Иван "));
        assertEquals(new Candidate("Иван").hashCode(), new Candidate("Иван").hashCode());
        assertNotEquals(new Candidate("Иван"), new Candidate("Мария"));
    }
}