import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Tally<T> {
    private final Map<T, Integer> scores;

    public Tally(Collection<T> keys) {
        if (keys == null) {
            throw new IllegalArgumentException("Список ключей не может быть null");
        }

        this.scores = new LinkedHashMap<>();

        for (T key : keys) {
            if (key == null) {
                throw new IllegalArgumentException("Ключ не может быть null");
            }

            scores.put(key, 0);
        }
    }

    public void add(T key, int points) {
        checkKey(key);

        scores.put(key, scores.get(key) + points);
    }

    public int get(T key) {
        checkKey(key);

        return scores.get(key);
    }

    public Map<T, Integer> asMap() {
        return new LinkedHashMap<>(scores);
    }

    public List<T> getLeaders() {
        int maxScore = Integer.MIN_VALUE;

        for (int score : scores.values()) {
            if (score > maxScore) {
                maxScore = score;
            }
        }

        List<T> leaders = new ArrayList<>();

        for (Map.Entry<T, Integer> entry : scores.entrySet()) {
            if (entry.getValue() == maxScore) {
                leaders.add(entry.getKey());
            }
        }

        return leaders;
    }

    private void checkKey(T key) {
        if (!scores.containsKey(key)) {
            throw new IllegalArgumentException("Неизвестный ключ подсчёта");
        }
    }
}
