import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class VoterTest {

    @Test
    public void testVoterCreation() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        Voter voter = new Voter(
                "Иван",
                List.of(alexander, maria)
        );

        assertEquals("Иван", voter.getName());
        assertEquals(2, voter.getPreferences().size());
        assertEquals(alexander, voter.getPreferences().get(0));
    }

    @Test
    public void testEmptyVoterName() {
        Candidate candidate = new Candidate("Александр");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Voter("", List.of(candidate))
        );
    }

    @Test
    public void testEmptyPreferences() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Voter("Иван", new ArrayList<>())
        );
    }

    @Test
    public void testNullPreferences() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Voter("Иван", null)
        );
    }

    @Test
    public void testDuplicatePreferences() {
        Candidate candidate = new Candidate("Александр");

        assertThrows(
                IllegalArgumentException.class,
                () -> new Voter(
                        "Иван",
                        List.of(candidate, candidate)
                )
        );
    }

    @Test
    public void testNullCandidateInPreferences() {
        List<Candidate> preferences = new ArrayList<>();
        preferences.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Voter("Иван", preferences)
        );
    }

    @Test
    public void testPreferencesAreCopied() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        List<Candidate> preferences = new ArrayList<>();
        preferences.add(alexander);

        Voter voter = new Voter("Иван", preferences);

        preferences.add(maria);

        assertEquals(1, voter.getPreferences().size());
    }
}
