import java.util.List;

public class Ballot {
    private List<Candidate> preferences;

    public Ballot(List<Candidate> preferences) {
        this.preferences = preferences;
    }

    public List<Candidate> getPreferences() {
        return preferences;
    }
}