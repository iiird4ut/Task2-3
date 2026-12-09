
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ElectionTest {

    @Test
    public void testElectionCreation() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election(
                "Центральный округ",
                List.of(a, b)
        );

        assertEquals("Центральный округ", election.getDistrictName());
        assertEquals(2, election.getCandidates().size());
        assertEquals(0, election.getBallots().size());
    }

    @Test
    public void testAddBallot() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        Voter voter = new Voter("Иван", List.of(a, b));
        election.addBallot(new Ballot(voter));

        assertEquals(1, election.getBallots().size());
    }

    @Test
    public void testJournalRecordsBallot() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        election.addBallot(
                new Ballot(new Voter("Иван", List.of(a, b)))
        );

        assertEquals(1, election.getEvents().size());
    }

    @Test
    public void testNullVotingMethod() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        assertThrows(
                IllegalArgumentException.class,
                () -> election.calculateResult(null)
        );
    }

    @Test
    public void testJournalRecordsCalculation() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        election.addBallot(
                new Ballot(new Voter("Иван", List.of(a, b)))
        );

        election.calculateResult(new MajorityMethod());

        assertEquals(2, election.getEvents().size());
    }

    @Test
    public void testJournalKeepsBallotData() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        election.addBallot(
                new Ballot(new Voter("Иван", List.of(b, a)))
        );

        VotingEvent event = election.getEvents().get(0);

        assertEquals(VotingEventType.BALLOT_ADDED, event.getType());
        assertEquals("Добавлен бюллетень №1", event.getDescription());
        assertEquals(List.of("Иван", "Б", "А"), event.getValues());
    }

    @Test
    public void testJournalKeepsResultData() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        election.addBallot(
                new Ballot(new Voter("Иван", List.of(b, a)))
        );

        election.calculateResult(new MajorityMethod());

        VotingEvent event = election.getEvents().get(1);

        assertEquals(VotingEventType.RESULT_CALCULATED, event.getType());
        assertEquals(List.of("MajorityMethod", "Б"), event.getValues());
    }
}
