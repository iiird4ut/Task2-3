import java.util.ArrayList;
import java.util.List;

public class Election {
    private List<Candidate> candidates;
    private List<Ballot> ballots;

    public Election(List<Candidate> candidates) {
        this.candidates = new ArrayList<>(candidates);
        this.ballots = new ArrayList<>();
    }

    public void addBallot(Ballot ballot) {
        List<Candidate> preferences = ballot.getPreferences();

        if (preferences.size() != candidates.size()) {
            throw new IllegalArgumentException("Неверное количество кандидатов");
        }

        for (Candidate candidate : preferences) {
            if (!candidates.contains(candidate)) {
                throw new IllegalArgumentException("Неизвестный кандидат");
            }

            if (preferences.indexOf(candidate) != preferences.lastIndexOf(candidate)) {
                throw new IllegalArgumentException("Кандидат указан несколько раз");
            }
        }

        ballots.add(ballot);
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public List<Ballot> getBallots() {
        return ballots;
    }
}