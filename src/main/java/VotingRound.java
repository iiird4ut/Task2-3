import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VotingRound {
    private final String name;
    private final Map<Candidate, Integer> scores;
    private final List<Candidate> winners;

    public VotingRound(String name, Map<Candidate, Integer> scores,
                       List<Candidate> winners) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название тура не может быть пустым");
        }

        if (scores == null || winners == null) {
            throw new IllegalArgumentException("Результаты тура не могут быть null");
        }

        this.name = name;
        this.scores = new HashMap<>(scores);
        this.winners = new ArrayList<>(winners);
    }

    public String getName() {
        return name;
    }

    public Map<Candidate, Integer> getScores() {
        return new HashMap<>(scores);
    }

    public List<Candidate> getWinners() {
        return new ArrayList<>(winners);
    }
}