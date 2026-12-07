
import java.util.ArrayList;
import java.util.List;

public class VotingComparison {

    private final List<VotingMethod> methods;

    public VotingComparison() {
        methods = new ArrayList<>();

        methods.add(new MajorityMethod());
        methods.add(new TwoRoundMethod());
        methods.add(new BordaMethod());
        methods.add(new CondorcetMethod());
        methods.add(new STVMethod());
    }

    public List<VotingResult> compare(Election election) {
        if (election == null) {
            throw new IllegalArgumentException("Выборы не могут быть null");
        }

        List<VotingResult> results = new ArrayList<>();

        for (VotingMethod method : methods) {
            results.add(method.calculate(election));
        }

        return results;
    }

    public List<String> getMethodNames() {
        List<String> names = new ArrayList<>();

        names.add("Относительное большинство");
        names.add("Два тура");
        names.add("Борда");
        names.add("Кондорсе");
        names.add("STV");

        return names;
    }
}
