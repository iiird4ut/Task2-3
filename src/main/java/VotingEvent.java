import java.util.ArrayList;
import java.util.List;

public class VotingEvent {
    private final VotingEventType type;
    private final String description;
    private final List<String> values;

    public VotingEvent(String description) {
        this(VotingEventType.GENERAL, description, new ArrayList<>());
    }

    public VotingEvent(VotingEventType type, String description, List<String> values) {
        if (type == null) {
            throw new IllegalArgumentException("Тип события не может быть null");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Описание события не может быть пустым");
        }

        if (values == null) {
            throw new IllegalArgumentException("Данные события не могут быть null");
        }

        this.type = type;
        this.description = description;
        this.values = new ArrayList<>(values);
    }

    public static VotingEvent ballotAdded(int number, Ballot ballot) {
        if (ballot == null) {
            throw new IllegalArgumentException("Бюллетень не может быть null");
        }

        List<String> values = new ArrayList<>();

        values.add(ballot.getVoter().getName());

        for (Candidate candidate : ballot.getPreferences()) {
            values.add(candidate.getName());
        }

        return new VotingEvent(
                VotingEventType.BALLOT_ADDED,
                "Добавлен бюллетень №" + number,
                values
        );
    }

    public static VotingEvent resultCalculated(String methodName, List<Candidate> winners) {
        if (methodName == null || methodName.trim().isEmpty()) {
            throw new IllegalArgumentException("Название метода не может быть пустым");
        }

        if (winners == null) {
            throw new IllegalArgumentException("Список победителей не может быть null");
        }

        List<String> values = new ArrayList<>();

        values.add(methodName);

        for (Candidate winner : winners) {
            values.add(winner.getName());
        }

        return new VotingEvent(
                VotingEventType.RESULT_CALCULATED,
                "Подсчёт голосов завершён",
                values
        );
    }

    public VotingEventType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public List<String> getValues() {
        return new ArrayList<>(values);
    }
}
