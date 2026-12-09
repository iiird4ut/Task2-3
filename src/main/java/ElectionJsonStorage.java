import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ElectionJsonStorage {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static void save(Election election, Path path) throws IOException {
        if (election == null || path == null) {
            throw new IllegalArgumentException("Выборы и путь не могут быть null");
        }

        ElectionData data = new ElectionData();

        data.districtName = election.getDistrictName();
        data.candidates = new ArrayList<>();
        data.ballots = new ArrayList<>();
        data.events = new ArrayList<>();

        for (Candidate candidate : election.getCandidates()) {
            data.candidates.add(candidate.getName());
        }

        for (Ballot ballot : election.getBallots()) {
            BallotData ballotData = new BallotData();

            ballotData.voterName = ballot.getVoter().getName();
            ballotData.preferences = new ArrayList<>();

            for (Candidate candidate : ballot.getPreferences()) {
                ballotData.preferences.add(candidate.getName());
            }

            data.ballots.add(ballotData);
        }

        for (VotingEvent event : election.getEvents()) {
            EventData eventData = new EventData();

            eventData.type = event.getType().name();
            eventData.description = event.getDescription();
            eventData.values = event.getValues();

            data.events.add(eventData);
        }

        Path parent = path.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(data, writer);
        }
    }

    public static Election load(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Путь не может быть null");
        }

        ElectionData data;

        try (Reader reader = Files.newBufferedReader(path)) {
            data = GSON.fromJson(reader, ElectionData.class);
        }

        if (data == null
                || data.districtName == null
                || data.candidates == null
                || data.ballots == null
                || data.events == null) {
            throw new IOException("Некорректный файл выборов");
        }

        Map<String, Candidate> candidatesByName = new HashMap<>();
        List<Candidate> candidates = new ArrayList<>();

        for (String name : data.candidates) {
            if (name == null || candidatesByName.containsKey(name)) {
                throw new IOException("Некорректный список кандидатов");
            }

            Candidate candidate = new Candidate(name);

            candidates.add(candidate);
            candidatesByName.put(name, candidate);
        }

        Election election = new Election(data.districtName, candidates);

        for (BallotData ballotData : data.ballots) {
            if (ballotData == null
                    || ballotData.voterName == null
                    || ballotData.preferences == null) {
                throw new IOException("Некорректный бюллетень");
            }

            List<Candidate> preferences = new ArrayList<>();

            for (String name : ballotData.preferences) {
                Candidate candidate = candidatesByName.get(name);

                if (candidate == null) {
                    throw new IOException("В бюллетене найден неизвестный кандидат");
                }

                preferences.add(candidate);
            }

            Voter voter = new Voter(ballotData.voterName, preferences);
            election.addBallot(new Ballot(voter));
        }

        List<VotingEvent> events = new ArrayList<>();

        for (EventData eventData : data.events) {
            if (eventData == null
                    || eventData.type == null
                    || eventData.description == null
                    || eventData.values == null) {
                throw new IOException("Некорректное событие в журнале");
            }

            try {
                VotingEventType type = VotingEventType.valueOf(eventData.type);

                events.add(new VotingEvent(
                        type,
                        eventData.description,
                        eventData.values
                ));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Неизвестный тип события", exception);
            }
        }

        election.restoreEvents(events);

        return election;
    }

    private static class ElectionData {
        private String districtName;
        private List<String> candidates;
        private List<BallotData> ballots;
        private List<EventData> events;
    }

    private static class BallotData {
        private String voterName;
        private List<String> preferences;
    }

    private static class EventData {
        private String type;
        private String description;
        private List<String> values;
    }
}
