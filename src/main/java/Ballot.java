package main.java;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ballot {
    private final List<Candidate> preferences;

    public Ballot(List<Candidate> preferences) {
        if (preferences == null || preferences.isEmpty()) {
            throw new IllegalArgumentException("Бюллетень не может быть пустым");
        }

        if (preferences.contains(null)) {
            throw new IllegalArgumentException("Бюллетень содержит пустого кандидата");
        }

        this.preferences = Collections.unmodifiableList(
                new ArrayList<>(preferences)
        );
    }

    public List<Candidate> getPreferences() {
        return preferences;
    }
}