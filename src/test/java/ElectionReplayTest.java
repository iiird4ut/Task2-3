import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ElectionReplayTest {

    @TempDir
    Path tempDir;

    private final List<Candidate> candidates = List.of(
            new Candidate("Мария"),
            new Candidate("Александр"),
            new Candidate("Иван"),
            new Candidate("Ольга")
    );

    private Election createElection(long seed) {
        Election election = new Election("Округ", candidates);

        for (Voter voter : new VoterGenerator(seed).generate(candidates, 15)) {
            election.addBallot(new Ballot(voter));
        }

        election.calculateResult(new BordaMethod());
        election.calculateResult(new MajorityMethod());

        return election;
    }

    private List<String> describeBallots(Election election) {
        List<String> result = new ArrayList<>();

        for (Ballot ballot : election.getBallots()) {
            StringBuilder text = new StringBuilder(ballot.getVoter().getName());

            for (Candidate candidate : ballot.getPreferences()) {
                text.append(" ").append(candidate.getName());
            }

            result.add(text.toString());
        }

        return result;
    }

    private List<String> describeEvents(Election election) {
        List<String> result = new ArrayList<>();

        for (VotingEvent event : election.getEvents()) {
            result.add(
                    event.getType() + "|" + event.getDescription() + "|" + event.getValues()
            );
        }

        return result;
    }

    @Test
    public void testReplayGivesSameBallots() {
        Election election = createElection(5);

        assertEquals(describeBallots(election), describeBallots(election.replay()));
    }

    @Test
    public void testReplayGivesSameJournal() {
        Election election = createElection(5);

        assertEquals(describeEvents(election), describeEvents(election.replay()));
    }

    @Test
    public void testReplayGivesSameResultsForAllMethods() {
        Election election = createElection(11);
        Election replayed = election.replay();

        VotingComparison comparison = new VotingComparison();

        Map<String, VotingResult> expected = comparison.compareByMethod(election);
        Map<String, VotingResult> actual = comparison.compareByMethod(replayed);

        for (String name : comparison.getMethodNames()) {
            assertEquals(expected.get(name).getWinners(), actual.get(name).getWinners());
            assertEquals(expected.get(name).getScores(), actual.get(name).getScores());
        }
    }

    @Test
    public void testReplayAfterJsonRoundTrip() throws IOException {
        Election election = createElection(21);
        Path file = tempDir.resolve("election.json");

        ElectionJsonStorage.save(election, file);

        Election loaded = ElectionJsonStorage.load(file);
        Election replayed = loaded.replay();

        assertEquals(describeBallots(election), describeBallots(replayed));
        assertEquals(describeEvents(election), describeEvents(replayed));
    }

    @Test
    public void testReplayCreatesNewElection() {
        Election election = createElection(5);
        Election replayed = election.replay();

        assertNotSame(election, replayed);

        replayed.addEvent(new VotingEvent("Только в копии"));

        assertEquals(election.getEvents().size() + 1, replayed.getEvents().size());
    }

    @Test
    public void testReplayKeepsCandidateOrder() {
        Election replayed = createElection(5).replay();

        assertEquals(candidates, replayed.getCandidates());
        assertEquals("Округ", replayed.getDistrictName());
    }

    @Test
    public void testReplayKeepsGeneralEvents() {
        Election election = new Election("Округ", candidates);

        election.addEvent(new VotingEvent("Начало голосования"));

        Election replayed = election.replay();

        assertEquals(1, replayed.getEvents().size());
        assertEquals(VotingEventType.GENERAL, replayed.getEvents().get(0).getType());
    }

    @Test
    public void testReplayEmptyJournal() {
        Election replayed = ElectionReplay.replay("Округ", candidates, new ArrayList<>());

        assertTrue(replayed.getBallots().isEmpty());
        assertTrue(replayed.getEvents().isEmpty());
    }

    @Test
    public void testUnknownCandidateInJournal() {
        List<VotingEvent> events = List.of(
                new VotingEvent(
                        VotingEventType.BALLOT_ADDED,
                        "Добавлен бюллетень №1",
                        List.of("Иван", "Неизвестный")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ElectionReplay.replay("Округ", candidates, events)
        );
    }

    @Test
    public void testBallotEventWithoutData() {
        List<VotingEvent> events = List.of(
                new VotingEvent(
                        VotingEventType.BALLOT_ADDED,
                        "Добавлен бюллетень №1",
                        List.of("Иван")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ElectionReplay.replay("Округ", candidates, events)
        );
    }

    @Test
    public void testUnknownMethodInJournal() {
        List<VotingEvent> events = List.of(
                new VotingEvent(
                        VotingEventType.RESULT_CALCULATED,
                        "Подсчёт голосов завершён",
                        List.of("UnknownMethod")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> ElectionReplay.replay("Округ", candidates, events)
        );
    }

    @Test
    public void testChangedResultInJournal() {
        Election election = createElection(5);
        List<VotingEvent> events = election.getEvents();

        List<VotingEvent> changed = new ArrayList<>(events.subList(0, events.size() - 1));

        changed.add(new VotingEvent(
                VotingEventType.RESULT_CALCULATED,
                "Подсчёт голосов завершён",
                List.of("MajorityMethod", "Нет такого победителя")
        ));

        assertThrows(
                IllegalStateException.class,
                () -> ElectionReplay.replay("Округ", candidates, changed)
        );
    }

    @Test
    public void testNullJournal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> ElectionReplay.replay("Округ", candidates, null)
        );
    }

    @Test
    public void testNullEventInJournal() {
        List<VotingEvent> events = new ArrayList<>();
        events.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> ElectionReplay.replay("Округ", candidates, events)
        );
    }

    @Test
    public void testCreateMethodByClassName() {
        assertEquals(
                STVMethod.class,
                VotingMethodFactory.createByClassName("STVMethod").getClass()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> VotingMethodFactory.createByClassName(null)
        );
    }
}