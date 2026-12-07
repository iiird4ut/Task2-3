import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class District {
    private final String name;
    private final List<Candidate> candidates;
    private final List<Ballot> ballots;

    public District(String name, List<Candidate> candidates) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название округа не может быть пустым");
        }

        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Список кандидатов не может быть пустым");
        }

        for (Candidate candidate : candidates) {
            if (candidate == null) {
                throw new IllegalArgumentException("Список содержит пустого кандидата");
            }
        }

        Set<Candidate> uniqueCandidates = new HashSet<>(candidates);

        if (uniqueCandidates.size() != candidates.size()) {
            throw new IllegalArgumentException("Кандидаты не должны повторяться");
        }

        this.name = name.trim();
        this.candidates = new ArrayList<>(candidates);
        this.ballots = new ArrayList<>();
    }

    public void addBallot(Ballot ballot) {
        if (ballot == null) {
            throw new IllegalArgumentException("Бюллетень не может быть null");
        }

        List<Candidate> preferences = ballot.getPreferences();

        if (preferences.size() != candidates.size()) {
            throw new IllegalArgumentException("Неверное количество кандидатов");
        }

        Set<Candidate> uniquePreferences = new HashSet<>(preferences);

        if (uniquePreferences.size() != preferences.size()) {
            throw new IllegalArgumentException("Кандидат указан несколько раз");
        }

        if (!candidates.containsAll(preferences)) {
            throw new IllegalArgumentException("Неизвестный кандидат");
        }

        for (Ballot existingBallot : ballots) {
            if (existingBallot.getVoter() == ballot.getVoter()) {
                throw new IllegalArgumentException("Избиратель уже проголосовал");
            }
        }

        ballots.add(ballot);
    }

    public String getName() {
        return name;
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(candidates);
    }

    public List<Ballot> getBallots() {
        return new ArrayList<>(ballots);
    }
}
