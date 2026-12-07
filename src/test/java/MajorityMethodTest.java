import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MajorityMethodTest {

    @Test
    public void testMajorityWinner() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");
        Candidate ivan = new Candidate("Иван");

        List<Candidate> candidates = new ArrayList<>(
                List.of(alexander, maria, ivan)
        );

        Election election = new Election(
                "Тестовый округ",
                candidates
        );

        addVoters(election, 3, alexander, maria, ivan);
        addVoters(election, 1, maria, ivan, alexander);
        addVoters(election, 1, ivan, maria, alexander);

        VotingResult result = election.calculateResult(
                new MajorityMethod()
        );

        assertEquals(1, result.getWinners().size());
        assertEquals(alexander, result.getWinners().get(0));
        assertEquals(3, result.getScores().get(alexander));
    }

    private void addVoters(
            Election election,
            int count,
            Candidate first,
            Candidate second,
            Candidate third
    ) {
        for (int i = 0; i < count; i++) {
            List<Candidate> preferences = new ArrayList<>(
                    List.of(first, second, third)
            );

            Voter voter = new Voter("Избиратель", preferences);
            election.addBallot(new Ballot(voter));
        }
    }
}
