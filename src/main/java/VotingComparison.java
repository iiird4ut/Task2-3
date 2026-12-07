
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class VotingComparison {

    private final Map<String, VotingMethod> methods;

    public VotingComparison() {
        methods = new LinkedHashMap<>();

        methods.put("Относительное большинство", new MajorityMethod());
        methods.put("Два тура", new TwoRoundMethod());
        methods.put("Борда", new BordaMethod());
        methods.put("Кондорсе", new CondorcetMethod());
        methods.put("STV", new STVMethod());
    }

    public List<VotingResult> compare(Election election) {
        return new ArrayList<>(compareByMethod(election).values());
    }

    public Map<String, VotingResult> compareByMethod(Election election) {
        if (election == null) {
            throw new IllegalArgumentException("Выборы не могут быть null");
        }

        return methods.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().calculate(election),
                        (first, second) -> first,
                        LinkedHashMap::new
                ));
    }

    public List<String> getMethodNames() {
        return new ArrayList<>(methods.keySet());
    }

    public Map<Integer, List<String>> groupByWinnerCount(
            Map<String, VotingResult> results
    ) {
        return results.entrySet()
                .stream()
                .collect(Collectors.groupingBy(
                        entry -> entry.getValue().getWinners().size(),
                        LinkedHashMap::new,
                        Collectors.mapping(
                                Map.Entry::getKey,
                                Collectors.toList()
                        )
                ));
    }

    public Map<Boolean, List<String>> partitionByHasWinner(
            Map<String, VotingResult> results
    ) {
        return results.entrySet()
                .stream()
                .collect(Collectors.partitioningBy(
                        entry -> !entry.getValue().getWinners().isEmpty(),
                        Collectors.mapping(
                                Map.Entry::getKey,
                                Collectors.toList()
                        )
                ));
    }

    public int getTotalWinnerCount(Map<String, VotingResult> results) {
        return results.values()
                .stream()
                .mapToInt(result -> result.getWinners().size())
                .sum();
    }
}
