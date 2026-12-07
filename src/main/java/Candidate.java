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

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Candidate)) {
            return false;
        }

        return name.equals(((Candidate) other).name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }
}