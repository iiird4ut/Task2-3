import java.util.List;
import java.util.Map;

public class VotingResult {
    private Map<Candidate, Integer> scores;
    private List<Candidate> winners;

    public VotingResult(Map<Candidate, Integer> scores, List<Candidate> winners) {
        this.scores = scores;
        this.winners = winners;
    }

    public Map<Candidate, Integer> getScores() {
        return scores;
    }

    public List<Candidate> getWinners() {
        return winners;
    }
}
