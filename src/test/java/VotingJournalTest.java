
import org.junit.jupiter.api.Test;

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
}
