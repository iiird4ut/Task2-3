import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VotingJournalTest {

    @Test
    public void testAddEvent() {
        VotingJournal journal = new VotingJournal();

        journal.addEvent(new VotingEvent("Начало голосования"));

        assertEquals(1, journal.getEvents().size());
    }

    @Test
    public void testNullEvent() {
        VotingJournal journal = new VotingJournal();

        assertThrows(
                IllegalArgumentException.class,
                () -> journal.addEvent(null)
        );
    }

    @Test
    public void testEventsAreCopied() {
        VotingJournal journal = new VotingJournal();

        journal.addEvent(new VotingEvent("Событие"));

        journal.getEvents().clear();

        assertEquals(1, journal.getEvents().size());
    }

    @Test
    public void testGetEventsByType() {
        VotingJournal journal = new VotingJournal();

        journal.addEvent(new VotingEvent("Начало голосования"));
        journal.addEvent(new VotingEvent("Ещё одно событие"));
        journal.addEvent(new VotingEvent(
                VotingEventType.RESULT_CALCULATED,
                "Подсчёт голосов завершён",
                java.util.List.of("BordaMethod")
        ));

        assertEquals(2, journal.getEventsByType(VotingEventType.GENERAL).size());
        assertEquals(1, journal.getEventsByType(VotingEventType.RESULT_CALCULATED).size());
        assertTrue(journal.getEventsByType(VotingEventType.BALLOT_ADDED).isEmpty());
    }

    @Test
    public void testCountByType() {
        VotingJournal journal = new VotingJournal();

        journal.addEvent(new VotingEvent("Первое"));
        journal.addEvent(new VotingEvent("Второе"));

        Map<VotingEventType, Long> counts = journal.countByType();

        assertEquals(1, counts.size());
        assertEquals(2L, counts.get(VotingEventType.GENERAL));
    }

    @Test
    public void testCountByTypeEmptyJournal() {
        assertTrue(new VotingJournal().countByType().isEmpty());
    }

    @Test
    public void testNullEventType() {
        VotingJournal journal = new VotingJournal();

        assertThrows(
                IllegalArgumentException.class,
                () -> journal.getEventsByType(null)
        );
    }
}
