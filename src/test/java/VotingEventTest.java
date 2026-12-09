import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VotingEventTest {

    @Test
    public void testSimpleEventHasGeneralType() {
        VotingEvent event = new VotingEvent("Начало голосования");

        assertEquals(VotingEventType.GENERAL, event.getType());
        assertEquals("Начало голосования", event.getDescription());
        assertTrue(event.getValues().isEmpty());
    }

    @Test
    public void testBallotAddedEvent() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Ballot ballot = new Ballot(new Voter("Иван", List.of(b, a)));

        VotingEvent event = VotingEvent.ballotAdded(3, ballot);

        assertEquals(VotingEventType.BALLOT_ADDED, event.getType());
        assertEquals("Добавлен бюллетень №3", event.getDescription());
        assertEquals(List.of("Иван", "Б", "А"), event.getValues());
    }

    @Test
    public void testResultCalculatedEvent() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        VotingEvent event = VotingEvent.resultCalculated(
                "BordaMethod",
                List.of(a, b)
        );

        assertEquals(VotingEventType.RESULT_CALCULATED, event.getType());
        assertEquals("Подсчёт голосов завершён", event.getDescription());
        assertEquals(List.of("BordaMethod", "А", "Б"), event.getValues());
    }

    @Test
    public void testResultCalculatedWithoutWinners() {
        VotingEvent event = VotingEvent.resultCalculated(
                "CondorcetMethod",
                new ArrayList<>()
        );

        assertEquals(List.of("CondorcetMethod"), event.getValues());
    }

    @Test
    public void testValuesAreCopied() {
        List<String> values = new ArrayList<>(List.of("а"));

        VotingEvent event = new VotingEvent(
                VotingEventType.GENERAL,
                "Событие",
                values
        );

        values.add("б");
        event.getValues().clear();

        assertEquals(List.of("а"), event.getValues());
    }

    @Test
    public void testNullType() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingEvent(null, "Событие", new ArrayList<>())
        );
    }

    @Test
    public void testEmptyDescription() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingEvent("  ")
        );
    }

    @Test
    public void testNullValues() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new VotingEvent(VotingEventType.GENERAL, "Событие", null)
        );
    }

    @Test
    public void testNullBallot() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VotingEvent.ballotAdded(1, null)
        );
    }

    @Test
    public void testEmptyMethodName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VotingEvent.resultCalculated("", new ArrayList<>())
        );
    }

    @Test
    public void testNullWinners() {
        assertThrows(
                IllegalArgumentException.class,
                () -> VotingEvent.resultCalculated("BordaMethod", null)
        );
    }
}
