import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ElectionReplay {

    private ElectionReplay() {
    }

    public static Election replay(
            String districtName,
            List<Candidate> candidates,
            List<VotingEvent> events
    ) {
        if (events == null) {
            throw new IllegalArgumentException("Журнал не может быть null");
        }

        Election election = new Election(districtName, candidates);

        Map<String, Candidate> candidatesByName = new HashMap<>();

        for (Candidate candidate : election.getCandidates()) {
            candidatesByName.put(candidate.getName(), candidate);
        }

        for (VotingEvent event : events) {
            if (event == null) {
                throw new IllegalArgumentException("Журнал содержит пустое событие");
            }

            switch (event.getType()) {
                case BALLOT_ADDED:
                    election.addBallot(createBallot(event, candidatesByName));
                    break;
                case RESULT_CALCULATED:
                    replayCalculation(election, event);
                    break;
                default:
                    election.addEvent(event);
            }
        }

        return election;
    }

    private static Ballot createBallot(
            VotingEvent event,
            Map<String, Candidate> candidatesByName
    ) {
        List<String> values = event.getValues();

        if (values.size() < 2) {
            throw new IllegalArgumentException("Событие бюллетеня не содержит данных");
        }

        List<Candidate> preferences = new ArrayList<>();

        for (String name : values.subList(1, values.size())) {
            Candidate candidate = candidatesByName.get(name);

            if (candidate == null) {
                throw new IllegalArgumentException(
                        "В журнале найден неизвестный кандидат: " + name
                );
            }

            preferences.add(candidate);
        }

        return new Ballot(new Voter(values.get(0), preferences));
    }

    private static void replayCalculation(Election election, VotingEvent event) {
        List<String> values = event.getValues();

        if (values.isEmpty()) {
            throw new IllegalArgumentException("Событие подсчёта не содержит метода");
        }

        VotingMethod method = VotingMethodFactory.createByClassName(values.get(0));

        election.calculateResult(method);

        List<VotingEvent> events = election.getEvents();
        VotingEvent created = events.get(events.size() - 1);

        if (!created.getValues().equals(values)) {
            throw new IllegalStateException(
                    "Результат подсчёта не совпадает с записью в журнале"
            );
        }
    }
}