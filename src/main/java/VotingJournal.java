
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

    public List<VotingEvent> getEventsByType(VotingEventType type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип события не может быть null");
        }

        return events.stream()
                .filter(event -> event.getType() == type)
                .collect(Collectors.toList());
    }

    public Map<VotingEventType, Long> countByType() {
        return events.stream()
                .collect(Collectors.groupingBy(
                        VotingEvent::getType,
                        () -> new EnumMap<>(VotingEventType.class),
                        Collectors.counting()
                ));
    }

    void replaceEvents(List<VotingEvent> newEvents) {
        if (newEvents == null) {
            throw new IllegalArgumentException("Список событий не может быть null");
        }

        events.clear();

        for (VotingEvent event : newEvents) {
            addEvent(event);
        }
    }
}
