import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DivergenceResult {
    private final long seed;
    private final int divergence;
    private final Election election;
    private final Map<String, List<Candidate>> winners;

    public DivergenceResult(
            long seed,
            int divergence,
            Election election,
            Map<String, List<Candidate>> winners
    ) {
        if (election == null || winners == null) {
            throw new IllegalArgumentException("Результат поиска не может содержать null");
        }

        if (divergence < 0) {
            throw new IllegalArgumentException("Расхождение не может быть отрицательным");
        }

        this.seed = seed;
        this.divergence = divergence;
        this.election = election;
        this.winners = new LinkedHashMap<>(winners);
    }

    public long getSeed() {
        return seed;
    }

    public int getDivergence() {
        return divergence;
    }

    public Election getElection() {
        return election;
    }

    public Map<String, List<Candidate>> getWinners() {
        Map<String, List<Candidate>> copy = new LinkedHashMap<>();

        for (Map.Entry<String, List<Candidate>> entry : winners.entrySet()) {
            copy.put(entry.getKey(), new ArrayList<>(entry.getValue()));
        }

        return copy;
    }
}