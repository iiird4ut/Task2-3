import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class VoterGenerator {

    private final Random random;

    public VoterGenerator(long seed) {
        this.random = new Random(seed);
    }

    public List<Voter> generate(List<Candidate> candidates, int count) {
        checkArguments(candidates, count);

        List<Voter> voters = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            List<Candidate> preferences = new ArrayList<>(candidates);

            Collections.shuffle(preferences, random);

            Voter voter = new Voter("Избиратель " + (i + 1), preferences);

            voters.add(voter);
        }

        return voters;
    }

    public List<Voter> generate(
            List<Candidate> candidates,
            int count,
            List<Double> weights
    ) {
        checkArguments(candidates, count);

        if (weights == null || weights.size() != candidates.size()) {
            throw new IllegalArgumentException(
                    "Число весов должно совпадать с числом кандидатов"
            );
        }

        for (Double weight : weights) {
            if (weight == null || !(weight > 0)) {
                throw new IllegalArgumentException("Вес должен быть положительным");
            }
        }

        List<Voter> voters = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            List<Candidate> remaining = new ArrayList<>(candidates);
            List<Double> remainingWeights = new ArrayList<>(weights);
            List<Candidate> preferences = new ArrayList<>();

            while (!remaining.isEmpty()) {
                int index = pickIndex(remainingWeights);

                preferences.add(remaining.remove(index));
                remainingWeights.remove(index);
            }

            voters.add(new Voter("Избиратель " + (i + 1), preferences));
        }

        return voters;
    }

    private int pickIndex(List<Double> weights) {
        double total = 0;

        for (double weight : weights) {
            total += weight;
        }

        double point = random.nextDouble() * total;
        double sum = 0;

        for (int i = 0; i < weights.size(); i++) {
            sum += weights.get(i);

            if (point < sum) {
                return i;
            }
        }

        return weights.size() - 1;
    }

    private void checkArguments(List<Candidate> candidates, int count) {
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Список кандидатов не может быть пустым");
        }

        if (count < 0) {
            throw new IllegalArgumentException("Количество избирателей не может быть отрицательным");
        }
    }
}