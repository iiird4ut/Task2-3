package main.java;
public class Candidate {
    private final String name;

    public Candidate(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя кандидата не может быть пустым");
        }

        this.name = name.trim();
    }

    public String getName() {
        return name;
    }
}