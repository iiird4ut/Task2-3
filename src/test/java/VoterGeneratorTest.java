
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
}
