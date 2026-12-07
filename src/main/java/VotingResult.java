package main.java;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VotingResult {
    private final Map<Candidate, Integer> scores;
    private final List<Candidate> winners;

    public VotingResult(Map<Candidate, Integer> scores, List<Candidate> winners) {
        if (scores == null || winners == null) {
            throw new IllegalArgumentException("Результат не может содержать null");
        }

        this.scores = Collections.unmodifiableMap(new HashMap<>(scores));
        this.winners = Collections.unmodifiableList(new ArrayList<>(winners));
    }

    public Map<Candidate, Integer> getScores() {
        return scores;
    }

    public List<Candidate> getWinners() {
        return winners;
    }
}