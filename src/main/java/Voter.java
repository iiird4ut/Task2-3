import java.util.ArrayList;
import java.util.List;

public class Voter {
    private final String name;
    private final List<Candidate> preferences;

    public Voter(String name, List<Candidate> preferences) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя избирателя не может быть пустым");
        }

        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException("Список предпочтений не может быть пустым");
        }

        if (preferences.contains(null)) {
            throw new IllegalArgumentException("Список содержит пустого кандидата");
        }

        if (preferences.size() != new java.util.HashSet<>(preferences).size()) {
            throw new IllegalArgumentException("Кандидаты не должны повторяться");
        }

        this.name = name.trim();
        this.preferences = new ArrayList<>(preferences);
    }

    public String getName() {
        return name;
    }

    public List<Candidate> getPreferences() {
        return new ArrayList<>(preferences);
    }
}