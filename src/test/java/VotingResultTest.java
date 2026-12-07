
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VotingResultTest {

    @Test
    public void testResultCreation() {
        Candidate candidate = new Candidate("Александр");

        Map<Candidate, Integer> scores = new HashMap<>();
        scores.put(candidate, 5);

        VotingResult result = new VotingResult(
                scores,
                List.of(candidate),
                new ArrayList<>()
        );

        assertEquals(5, result.getScores().get(candidate));
        assertEquals(candidate, result.getWinners().get(0));
    }

    @Test
    public void testNullScores() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingResult(null, List.of(), List.of())
        );
    }

    @Test
    public void testNullWinners() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingResult(new HashMap<>(), null, List.of())
        );
    }

    @Test
    public void testNullRounds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingResult(new HashMap<>(), List.of(), null)
        );
    }
}
