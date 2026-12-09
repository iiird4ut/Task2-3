import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TallyTest {

    @Test
    public void testNewTallyStartsFromZero() {
        Tally<String> tally = new Tally<>(List.of("а", "б"));

        assertEquals(0, tally.get("а"));
        assertEquals(0, tally.get("б"));
    }

    @Test
    public void testAddPoints() {
        Tally<String> tally = new Tally<>(List.of("а", "б"));

        tally.add("а", 2);
        tally.add("а", 3);

        assertEquals(5, tally.get("а"));
        assertEquals(0, tally.get("б"));
    }

    @Test
    public void testSingleLeader() {
        Tally<String> tally = new Tally<>(List.of("а", "б", "в"));

        tally.add("б", 4);
        tally.add("в", 1);

        assertEquals(List.of("б"), tally.getLeaders());
    }

    @Test
    public void testLeadersKeepKeyOrder() {
        Tally<String> tally = new Tally<>(List.of("в", "а", "б"));

        tally.add("б", 2);
        tally.add("в", 2);

        assertEquals(List.of("в", "б"), tally.getLeaders());
    }

    @Test
    public void testAllZeroAreLeaders() {
        Tally<String> tally = new Tally<>(List.of("а", "б"));

        assertEquals(List.of("а", "б"), tally.getLeaders());
    }

    @Test
    public void testEmptyTallyHasNoLeaders() {
        Tally<String> tally = new Tally<>(new ArrayList<>());

        assertTrue(tally.getLeaders().isEmpty());
    }

    @Test
    public void testNegativePoints() {
        Tally<String> tally = new Tally<>(List.of("а", "б"));

        tally.add("а", -1);

        assertEquals(List.of("б"), tally.getLeaders());
    }

    @Test
    public void testWorksWithCandidates() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Tally<Candidate> tally = new Tally<>(List.of(a, b));

        tally.add(b, 1);

        assertEquals(1, tally.get(new Candidate("Б")));
        assertEquals(List.of(b), tally.getLeaders());
    }

    @Test
    public void testAsMapIsCopied() {
        Tally<String> tally = new Tally<>(List.of("а"));

        Map<String, Integer> scores = tally.asMap();
        scores.put("а", 100);

        assertEquals(0, tally.get("а"));
    }

    @Test
    public void testUnknownKey() {
        Tally<String> tally = new Tally<>(List.of("а"));

        assertThrows(IllegalArgumentException.class, () -> tally.add("б", 1));
        assertThrows(IllegalArgumentException.class, () -> tally.get("б"));
    }

    @Test
    public void testNullKeys() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Tally<String>(null)
        );
    }

    @Test
    public void testNullKeyInList() {
        List<String> keys = new ArrayList<>();
        keys.add(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> new Tally<>(keys)
        );
    }
}
