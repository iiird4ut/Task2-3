import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class DivergenceSearch {
    private final List<Candidate> candidates;
    private final int voterCount;
    private final List<Double> weights;

    public DivergenceSearch(List<Candidate> candidates, int voterCount) {
        this(candidates, voterCount, uniformWeights(candidates));
    }

    public DivergenceSearch(
            List<Candidate> candidates,
            int voterCount,
            List<Double> weights
    ) {
        if (candidates == null || candidates.size() < 2) {
            throw new IllegalArgumentException("Для поиска нужны минимум два кандидата");
        }

        if (voterCount < 1) {
            throw new IllegalArgumentException("Нужен хотя бы один избиратель");
        }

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

        this.candidates = new ArrayList<>(candidates);
        this.voterCount = voterCount;
        this.weights = new ArrayList<>(weights);
    }

    public DivergenceResult searchSequential(long baseSeed, int attempts) {
        checkAttempts(attempts);

        return searchRange(baseSeed, 0, attempts);
    }

    public DivergenceResult search(long baseSeed, int attempts, int threads) {
        checkAttempts(attempts);

        if (threads < 1) {
            throw new IllegalArgumentException("Число потоков должно быть положительным");
        }

        int workers = Math.min(threads, attempts);
        int chunk = (attempts + workers - 1) / workers;

        ExecutorService pool = Executors.newFixedThreadPool(workers);

        try {
            List<Future<DivergenceResult>> futures = new ArrayList<>();

            for (int from = 0; from < attempts; from += chunk) {
                int start = from;
                int end = Math.min(from + chunk, attempts);

                Callable<DivergenceResult> task =
                        () -> searchRange(baseSeed, start, end);

                futures.add(pool.submit(task));
            }

            DivergenceResult best = null;

            for (Future<DivergenceResult> future : futures) {
                DivergenceResult result = getResult(future);

                if (best == null || result.getDivergence() > best.getDivergence()) {
                    best = result;
                }
            }

            return best;
        } finally {
            pool.shutdownNow();
        }
    }

    public static int measureDivergence(Map<String, List<Candidate>> winners) {
        if (winners == null) {
            throw new IllegalArgumentException("Победители не могут быть null");
        }

        return (int) winners.values()
                .stream()
                .distinct()
                .count();
    }

    private DivergenceResult searchRange(long baseSeed, int from, int to) {
        DivergenceResult best = null;

        for (int i = from; i < to; i++) {
            DivergenceResult result = evaluate(baseSeed + i);

            if (best == null || result.getDivergence() > best.getDivergence()) {
                best = result;
            }
        }

        return best;
    }

    private DivergenceResult evaluate(long seed) {
        Election election = new Election("Округ поиска", candidates);

        for (Voter voter : new VoterGenerator(seed).generate(candidates, voterCount, weights)) {
            election.addBallot(new Ballot(voter));
        }

        Map<String, VotingResult> results =
                new VotingComparison().compareByMethod(election);

        Map<String, List<Candidate>> winners = new LinkedHashMap<>();

        for (Map.Entry<String, VotingResult> entry : results.entrySet()) {
            winners.put(entry.getKey(), entry.getValue().getWinners());
        }

        return new DivergenceResult(
                seed,
                measureDivergence(winners),
                election,
                winners
        );
    }

    private DivergenceResult getResult(Future<DivergenceResult> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Поиск прерван", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();

            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }

            throw new IllegalStateException("Ошибка при поиске", cause);
        }
    }

    private void checkAttempts(int attempts) {
        if (attempts < 1) {
            throw new IllegalArgumentException("Число попыток должно быть положительным");
        }
    }

    private static List<Double> uniformWeights(List<Candidate> candidates) {
        List<Double> weights = new ArrayList<>();

        if (candidates != null) {
            for (int i = 0; i < candidates.size(); i++) {
                weights.add(1.0);
            }
        }

        return weights;
    }
}