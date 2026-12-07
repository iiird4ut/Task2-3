package main.java;

public class VotingEvent {
    private final String description;

    public VotingEvent(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание события не может быть пустым");
        }

        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
