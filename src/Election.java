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
        ballots.add(ballot);
    }

    public List<Candidate> getCandidates() {
        return candidates;
    }

    public List<Ballot> getBallots() {
        return ballots;
    }
}