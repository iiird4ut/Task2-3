import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class BallotTest {

    @Test
    public void testBallotCreation() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");
        Voter voter = new Voter("Иван", List.of(a, b));

        Ballot ballot = new Ballot(voter);

        assertEquals(voter, ballot.getVoter());
        assertEquals(List.of(a, b), ballot.getPreferences());
    }

    @Test
    public void testNullVoter() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Ballot(null)
        );
    }

    @Test
    public void testPreferencesAreCopied() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");
        Voter voter = new Voter("Иван", List.of(a, b));

        Ballot ballot = new Ballot(voter);
        List<Candidate> preferences = ballot.getPreferences();

        preferences.clear();

        assertEquals(2, ballot.getPreferences().size());
    }
}
