package main.java;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Election {
    private final List<Candidate> candidates;
    private final List<Ballot> ballots;
    private final VotingJournal journal;

    public Election(List<Candidate> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Список кандидатов не может быть пустым");
        }

        if (candidates.contains(null)) {
            throw new IllegalArgumentException("Список содержит пустого кандидата");
        }

        Set<Candidate> uniqueCandidates = new HashSet<>(candidates);

        if (uniqueCandidates.size() != candidates.size()) {
            throw new IllegalArgumentException("Кандидаты не должны повторяться");
        }

        this.candidates = new ArrayList<>(candidates);
        this.ballots = new ArrayList<>();
        this.journal = new VotingJournal();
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

        ballots.add(ballot);

        VotingEvent event = new VotingEvent(
                "Добавлен бюллетень №" + ballots.size()
        );

        journal.addEvent(event);
    }

    public VotingResult calculateResult(VotingMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Метод голосования не может быть null");
        }

        VotingResult result = method.calculate(this);

        journal.addEvent(new VotingEvent("Подсчёт голосов завершён"));

        return result;
    }

    public List<Candidate> getCandidates() {
        return new ArrayList<>(candidates);
    }

    public List<Ballot> getBallots() {
        return new ArrayList<>(ballots);
    }

    public List<VotingEvent> getEvents() {
        return journal.getEvents();
    }
}
