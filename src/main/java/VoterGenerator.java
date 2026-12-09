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
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("Список кандидатов не может быть пустым");
        }

        if (count < 0) {
            throw new IllegalArgumentException("Количество избирателей не может быть отрицательным");
        }

        List<Voter> voters = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            List<Candidate> preferences = new ArrayList<>(candidates);

            Collections.shuffle(preferences, random);

            Voter voter = new Voter("Избиратель " + (i + 1), preferences);

            voters.add(voter);
        }

        return voters;
    }
}
