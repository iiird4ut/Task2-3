import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

public class VotingComparisonTest {

    @Test
    public void testComparisonContainsFiveMethods() {
        VotingComparison comparison = new VotingComparison();

        assertEquals(5, comparison.getMethodNames().size());
    }

    @Test
    public void testComparisonReturnsFiveResults() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");
        Candidate c = new Candidate("В");

        Election election = new Election(
                "Округ",
                List.of(a, b, c)
        );

        for (int i = 0; i < 5; i++) {
            election.addBallot(
                    new Ballot(new Voter("Избиратель " + i, List.of(a, b, c)))
            );
        }

        VotingComparison comparison = new VotingComparison();
        List<VotingResult> results = comparison.compare(election);

        assertEquals(5, results.size());
    }

    @Test
    public void testNullElection() {
        VotingComparison comparison = new VotingComparison();

        assertThrows(
                IllegalArgumentException.class,
                () -> comparison.compare(null)
        );
    }

    @Test
    public void testSameBallotsGiveDifferentWinners() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");
        Candidate c = new Candidate("В");

        Election election = new Election("Округ", List.of(a, b, c));

        addVoters(election, 4, List.of(a, b, c));
        addVoters(election, 3, List.of(b, c, a));
        addVoters(election, 2, List.of(c, b, a));

        Map<String, VotingResult> results =
                new VotingComparison().compareByMethod(election);

        assertEquals(List.of(a), results.get("Относительное большинство").getWinners());
        assertEquals(List.of(b), results.get("Борда").getWinners());
        assertEquals(List.of(b), results.get("Кондорсе").getWinners());

        Set<List<Candidate>> distinctWinners = new HashSet<>();

        for (VotingResult result : results.values()) {
            distinctWinners.add(result.getWinners());
        }

        assertTrue(distinctWinners.size() > 1);
    }

    @Test
    public void testSameSeedGivesSameResults() {
        Map<String, List<String>> first = winnersBySeed(42L);
        Map<String, List<String>> second = winnersBySeed(42L);

        assertEquals(first, second);
        assertEquals(5, first.size());
    }

    @Test
    public void testSeededElectionRunsAllMethods() {
        for (long seed = 1; seed <= 20; seed++) {
            Map<String, List<String>> winners = winnersBySeed(seed);

            for (List<String> names : winners.values()) {
                assertTrue(names.size() <= 3);
            }
        }
    }

    private Map<String, List<String>> winnersBySeed(long seed) {
        Random random = new Random(seed);

        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        Election election = new Election("Округ", candidates);

        for (int i = 0; i < 21; i++) {
            List<Candidate> preferences = new ArrayList<>(candidates);
            Collections.shuffle(preferences, random);

            election.addBallot(
                    new Ballot(new Voter("Избиратель " + i, preferences))
            );
        }

        Map<String, VotingResult> results =
                new VotingComparison().compareByMethod(election);

        Map<String, List<String>> winners = new java.util.LinkedHashMap<>();

        for (Map.Entry<String, VotingResult> entry : results.entrySet()) {
            List<String> names = new ArrayList<>();

            for (Candidate winner : entry.getValue().getWinners()) {
                names.add(winner.getName());
            }

            winners.put(entry.getKey(), names);
        }

        return winners;
    }

    private void addVoters(Election election, int count, List<Candidate> order) {
        int start = election.getBallots().size();

        for (int i = 0; i < count; i++) {
            election.addBallot(
                    new Ballot(new Voter("Избиратель " + (start + i), order))
            );
        }
    }
}