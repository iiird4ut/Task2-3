import java.util.ArrayList;
import java.util.List;

public class MonotonicityViolation {
    private final Candidate winner;
    private final int ballotNumber;
    private final List<Candidate> changedPreferences;
    private final List<Candidate> newWinners;

    public MonotonicityViolation(
            Candidate winner,
            int ballotNumber,
            List<Candidate> changedPreferences,
            List<Candidate> newWinners
    ) {
        if (winner == null || changedPreferences == null || newWinners == null) {
            throw new IllegalArgumentException("Данные нарушения не могут быть null");
        }

        if (ballotNumber < 1) {
            throw new IllegalArgumentException("Номер бюллетеня должен быть положительным");
        }

        this.winner = winner;
        this.ballotNumber = ballotNumber;
        this.changedPreferences = new ArrayList<>(changedPreferences);
        this.newWinners = new ArrayList<>(newWinners);
    }

    public Candidate getWinner() {
        return winner;
    }

    public int getBallotNumber() {
        return ballotNumber;
    }

    public List<Candidate> getChangedPreferences() {
        return new ArrayList<>(changedPreferences);
    }

    public List<Candidate> getNewWinners() {
        return new ArrayList<>(newWinners);
    }
}