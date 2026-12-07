import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CondorcetParadoxTest {

    @Test
    public void testCondorcetParadox() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");
        Candidate ivan = new Candidate("Иван");

        List<Candidate> candidates = new ArrayList<>();

        candidates.add(alexander);
        candidates.add(maria);
        candidates.add(ivan);

        Election election = new Election("Тестовый округ", candidates);

        addVoters(election, 3, alexander, maria, ivan);
        addVoters(election, 2, maria, ivan, alexander);
        addVoters(election, 2, ivan, alexander, maria);

        VotingResult result = election.calculateResult(new CondorcetMethod());

        assertTrue(result.getWinners().isEmpty());
        assertEquals(3, result.getRounds().size());

        assertEquals(5, result.getRounds().get(0).getScores().get(alexander));
        assertEquals(2, result.getRounds().get(0).getScores().get(maria));

        assertEquals(3, result.getRounds().get(1).getScores().get(alexander)); // было: Мария 5
        assertEquals(4, result.getRounds().get(1).getScores().get(ivan));      // было: Иван 2

        assertEquals(5, result.getRounds().get(2).getScores().get(maria));     // было: Иван 5
        assertEquals(2, result.getRounds().get(2).getScores().get(ivan));      // было: Александр 2
    }

    private void addVoters(
            Election election,
            int count,
            Candidate first,
            Candidate second,
            Candidate third
    ) {
        for (int i = 0; i < count; i++) {
            List<Candidate> preferences = new ArrayList<>();

            preferences.add(first);
            preferences.add(second);
            preferences.add(third);

            Voter voter = new Voter("Избиратель " + i, preferences);

            election.addBallot(new Ballot(voter));
        }
    }
}