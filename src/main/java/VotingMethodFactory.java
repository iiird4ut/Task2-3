import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class VotingMethodFactory {
    private static final Map<String, Supplier<VotingMethod>> CREATORS =
            new LinkedHashMap<>();

    static {
        CREATORS.put("Относительное большинство", MajorityMethod::new);
        CREATORS.put("Два тура", TwoRoundMethod::new);
        CREATORS.put("Борда", BordaMethod::new);
        CREATORS.put("Кондорсе", CondorcetMethod::new);
        CREATORS.put("STV", STVMethod::new);
    }

    private VotingMethodFactory() {
    }

    public static VotingMethod create(String name) {
        Supplier<VotingMethod> creator = CREATORS.get(name);

        if (creator == null) {
            throw new IllegalArgumentException(
                    "Неизвестный метод голосования: " + name
            );
        }

        return creator.get();
    }

    public static VotingMethod createByClassName(String className) {
        for (Supplier<VotingMethod> creator : CREATORS.values()) {
            VotingMethod method = creator.get();

            if (method.getClass().getSimpleName().equals(className)) {
                return method;
            }
        }

        throw new IllegalArgumentException(
                "Неизвестный метод голосования: " + className
        );
    }

    public static List<String> getMethodNames() {
        return new ArrayList<>(CREATORS.keySet());
    }
}