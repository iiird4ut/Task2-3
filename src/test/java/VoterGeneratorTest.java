import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class VoterGeneratorTest {

    @Test
    public void testGenerateVoters() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        VoterGenerator generator = new VoterGenerator(42);
        List<Voter> voters = generator.generate(candidates, 10);

        assertEquals(10, voters.size());
    }

    @Test
    public void testGeneratedPreferencesContainAllCandidates() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        VoterGenerator generator = new VoterGenerator(42);
        List<Voter> voters = generator.generate(candidates, 10);

        for (Voter voter : voters) {
            assertEquals(
                    new HashSet<>(candidates),
                    new HashSet<>(voter.getPreferences())
            );
        }
    }

    @Test
    public void testSameSeedGivesSamePreferences() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        VoterGenerator first = new VoterGenerator(42);
        VoterGenerator second = new VoterGenerator(42);

        List<Voter> firstVoters = first.generate(candidates, 10);
        List<Voter> secondVoters = second.generate(candidates, 10);

        for (int i = 0; i < firstVoters.size(); i++) {
            assertEquals(
                    firstVoters.get(i).getPreferences(),
                    secondVoters.get(i).getPreferences()
            );
        }
    }

    @Test
    public void testGeneratedVotersHaveDifferentObjects() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б")
        );

        VoterGenerator generator = new VoterGenerator(42);
        List<Voter> voters = generator.generate(candidates, 5);

        assertEquals(5, new HashSet<>(voters).size());
    }

    @Test
    public void testZeroVoters() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б")
        );

        VoterGenerator generator = new VoterGenerator(42);

        assertTrue(generator.generate(candidates, 0).isEmpty());
    }

    @Test
    public void testNegativeCount() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б")
        );

        VoterGenerator generator = new VoterGenerator(42);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, -1)
        );
    }

    @Test
    public void testNullCandidates() {
        VoterGenerator generator = new VoterGenerator(42);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(null, 10)
        );
    }

    @Test
    public void testEmptyCandidates() {
        VoterGenerator generator = new VoterGenerator(42);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(new ArrayList<>(), 10)
        );
    }

    private int countFirstPlaces(List<Voter> voters, Candidate candidate) {
        int count = 0;

        for (Voter voter : voters) {
            if (voter.getPreferences().get(0).equals(candidate)) {
                count++;
            }
        }

        return count;
    }

    @Test
    public void testWeightedGenerationKeepsAllCandidates() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        List<Voter> voters = new VoterGenerator(7)
                .generate(candidates, 50, List.of(3.0, 2.0, 1.0));

        assertEquals(50, voters.size());

        for (Voter voter : voters) {
            assertEquals(
                    new HashSet<>(candidates),
                    new HashSet<>(voter.getPreferences())
            );
            assertEquals(3, voter.getPreferences().size());
        }
    }

    @Test
    public void testHeavyWeightGivesMostFirstPlaces() {
        Candidate a = new Candidate("А");
        List<Candidate> candidates = List.of(a, new Candidate("Б"), new Candidate("В"));

        List<Voter> voters = new VoterGenerator(42)
                .generate(candidates, 1000, List.of(10.0, 1.0, 1.0));

        assertTrue(countFirstPlaces(voters, a) > 700);
    }

    @Test
    public void testEqualWeightsGiveBalancedFirstPlaces() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");
        Candidate c = new Candidate("В");

        List<Voter> voters = new VoterGenerator(42)
                .generate(List.of(a, b, c), 1500, List.of(1.0, 1.0, 1.0));

        for (Candidate candidate : List.of(a, b, c)) {
            int count = countFirstPlaces(voters, candidate);

            assertTrue(count > 400 && count < 600);
        }
    }

    @Test
    public void testWeightedSameSeedGivesSamePreferences() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        List<Double> weights = List.of(5.0, 2.0, 1.0);

        List<Voter> first = new VoterGenerator(9).generate(candidates, 30, weights);
        List<Voter> second = new VoterGenerator(9).generate(candidates, 30, weights);

        for (int i = 0; i < first.size(); i++) {
            assertEquals(first.get(i).getPreferences(), second.get(i).getPreferences());
        }
    }

    @Test
    public void testWeightsSizeMismatch() {
        List<Candidate> candidates = List.of(new Candidate("А"), new Candidate("Б"));
        VoterGenerator generator = new VoterGenerator(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, 5, List.of(1.0))
        );
    }

    @Test
    public void testNullWeights() {
        List<Candidate> candidates = List.of(new Candidate("А"), new Candidate("Б"));
        VoterGenerator generator = new VoterGenerator(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, 5, null)
        );
    }

    @Test
    public void testNotPositiveWeights() {
        List<Candidate> candidates = List.of(new Candidate("А"), new Candidate("Б"));
        VoterGenerator generator = new VoterGenerator(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, 5, List.of(1.0, 0.0))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, 5, List.of(1.0, -2.0))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, 5, List.of(1.0, Double.NaN))
        );
    }

    @Test
    public void testWeightedInvalidCountAndCandidates() {
        VoterGenerator generator = new VoterGenerator(1);
        List<Candidate> candidates = List.of(new Candidate("А"));

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(candidates, -1, List.of(1.0))
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(null, 5, List.of(1.0))
        );
    }

    @Test
    public void testWeightedZeroVoters() {
        List<Candidate> candidates = List.of(new Candidate("А"), new Candidate("Б"));

        assertTrue(
                new VoterGenerator(1).generate(candidates, 0, List.of(1.0, 2.0)).isEmpty()
        );
    }
}