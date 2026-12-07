import org.junit.jupiter.api.Test;
import java.util.List;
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
}
