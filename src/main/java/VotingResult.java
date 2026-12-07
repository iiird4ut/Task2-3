import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class VotingResult {
    private final Map<Candidate, Integer> scores;
    private final List<Candidate> winners;
    private final List<VotingRound> rounds;

    public VotingResult(Map<Candidate, Integer> scores,
                        List<Candidate> winners,
                        List<VotingRound> rounds) {
        if (scores == null || winners == null || rounds == null) {
            throw new IllegalArgumentException("Результат не может содержать null");
        }

        this.scores = new HashMap<>(scores);
        this.winners = new ArrayList<>(winners);
        this.rounds = new ArrayList<>(rounds);
    }

    public Map<Candidate, Integer> getScores() {
        return new HashMap<>(scores);
    }

    public List<Candidate> getWinners() {
        return new ArrayList<>(winners);
    }

    public List<VotingRound> getRounds() {
        return new ArrayList<>(rounds);
    }
}