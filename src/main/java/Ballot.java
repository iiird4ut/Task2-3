import java.util.ArrayList;
import java.util.List;

public class Ballot {
    private final Voter voter;
    private final List<Candidate> preferences;

    public Ballot(Voter voter) {
        if (voter == null) {
            throw new IllegalArgumentException("Избиратель не может быть null");
        }

        this.voter = voter;
        this.preferences = new ArrayList<>(voter.getPreferences());
    }

    public Voter getVoter() {
        return voter;
    }

    public List<Candidate> getPreferences() {
        return new ArrayList<>(preferences);
    }
}