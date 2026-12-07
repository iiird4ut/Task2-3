
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DistrictTest {

    @Test
    public void testDistrictCreation() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        District district = new District(
                "Центральный округ",
                List.of(alexander, maria)
        );

        assertEquals("Центральный округ", district.getName());
        assertEquals(2, district.getCandidates().size());
    }

    @Test
    public void testEmptyDistrictName() {
        Candidate candidate = new Candidate("Александр");

        assertThrows(
                IllegalArgumentException.class,
                () -> new District("", List.of(candidate))
        );
    }

    @Test
    public void testEmptyCandidates() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new District("Округ", new ArrayList<>())
        );
    }

    @Test
    public void testNullCandidate() {
        List<Candidate> candidates = new ArrayList<>();
        candidates.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new District("Округ", candidates)
        );
    }

    @Test
    public void testDuplicateCandidates() {
        Candidate candidate = new Candidate("Александр");

        assertThrows(
                IllegalArgumentException.class,
                () -> new District(
                        "Округ",
                        List.of(candidate, candidate)
                )
        );
    }

    @Test
    public void testAddValidBallot() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        District district = new District(
                "Округ",
                List.of(alexander, maria)
        );

        Voter voter = new Voter(
                "Иван",
                List.of(alexander, maria)
        );

        district.addBallot(new Ballot(voter));

        assertEquals(1, district.getBallots().size());
    }

    @Test
    public void testRejectUnknownCandidate() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");
        Candidate ivan = new Candidate("Иван");

        District district = new District(
                "Округ",
                List.of(alexander, maria)
        );

        Voter voter = new Voter(
                "Пётр",
                List.of(alexander, ivan)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> district.addBallot(new Ballot(voter))
        );
    }

    @Test
    public void testRejectIncompletePreferences() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        District district = new District(
                "Округ",
                List.of(alexander, maria)
        );

        Voter voter = new Voter(
                "Иван",
                List.of(alexander)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> district.addBallot(new Ballot(voter))
        );
    }

    @Test
    public void testRejectRepeatedVoter() {
        Candidate alexander = new Candidate("Александр");
        Candidate maria = new Candidate("Мария");

        District district = new District(
                "Округ",
                List.of(alexander, maria)
        );

        Voter voter = new Voter(
                "Иван",
                List.of(alexander, maria)
        );

        district.addBallot(new Ballot(voter));

        assertThrows(
                IllegalArgumentException.class,
                () -> district.addBallot(new Ballot(voter))
        );
    }

    @Test
    public void testRejectNullBallot() {
        Candidate candidate = new Candidate("Александр");

        District district = new District(
                "Округ",
                List.of(candidate)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> district.addBallot(null)
        );
    }
}
