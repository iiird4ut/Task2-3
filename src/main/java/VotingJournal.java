package main.java;


import java.util.ArrayList;
import java.util.List;

public class VotingJournal {
    private final List<VotingEvent> events;

    public VotingJournal() {
        this.events = new ArrayList<>();
    }

    public void addEvent(VotingEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Событие не может быть null");
        }

        events.add(event);
    }

    public List<VotingEvent> getEvents() {
        return new ArrayList<>(events);
    }
}

