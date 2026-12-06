import java.util.Map;

public class VotingResult {
    private Map<Candidate, Integer> scores;
    private Candidate winner;

    public VotingResult(Map<Candidate, Integer> scores, Candidate winner) {
        this.scores = scores;
        this.winner = winner;
    }

    public Map<Candidate, Integer> getScores() {
        return scores;
    }

    public Candidate getWinner() {
        return winner;
    }
}