import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class ProtocolExporter {

    private ProtocolExporter() {
    }

    public static Map<String, Path> export(
            Election election,
            Path directory,
            int threads
    ) throws IOException {
        if (election == null || directory == null) {
            throw new IllegalArgumentException("Выборы и папка не могут быть null");
        }

        if (threads < 1) {
            throw new IllegalArgumentException("Число потоков должно быть положительным");
        }

        Files.createDirectories(directory);

        List<String> names = VotingMethodFactory.getMethodNames();
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        try {
            List<Future<Path>> futures = new ArrayList<>();

            for (String name : names) {
                Callable<Path> task = () -> writeProtocol(election, directory, name);

                futures.add(pool.submit(task));
            }

            Map<String, Path> files = new LinkedHashMap<>();

            for (int i = 0; i < names.size(); i++) {
                files.put(names.get(i), getFile(futures.get(i)));
            }

            return files;
        } finally {
            pool.shutdownNow();
        }
    }

    public static String formatProtocol(
            String methodName,
            Election election,
            VotingResult result
    ) {
        if (methodName == null || election == null || result == null) {
            throw new IllegalArgumentException("Данные протокола не могут быть null");
        }

        StringBuilder text = new StringBuilder();

        text.append("Метод: ").append(methodName).append("\n");
        text.append("Округ: ").append(election.getDistrictName()).append("\n");
        text.append("Бюллетеней: ").append(election.getBallots().size()).append("\n");

        for (VotingRound round : result.getRounds()) {
            text.append("\n").append(round.getName()).append("\n");

            for (Candidate candidate : election.getCandidates()) {
                text.append(candidate.getName())
                        .append(": ")
                        .append(round.getScores().getOrDefault(candidate, 0))
                        .append("\n");
            }

            text.append("Победители тура: ")
                    .append(getWinnerNames(round.getWinners()))
                    .append("\n");
        }

        text.append("\nИтоговый результат: ")
                .append(getWinnerNames(result.getWinners()))
                .append("\n");

        return text.toString();
    }

    private static Path writeProtocol(
            Election election,
            Path directory,
            String name
    ) throws IOException {
        VotingMethod method = VotingMethodFactory.create(name);
        VotingResult result = method.calculate(election);

        Path file = directory.resolve(method.getClass().getSimpleName() + ".txt");

        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write(formatProtocol(name, election, result));
        }

        return file;
    }

    private static Path getFile(Future<Path> future) throws IOException {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IOException("Запись протоколов прервана", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();

            if (cause instanceof IOException) {
                throw (IOException) cause;
            }

            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }

            throw new IOException("Не удалось записать протокол", cause);
        }
    }

    private static String getWinnerNames(List<Candidate> winners) {
        if (winners.isEmpty()) {
            return "Не определён";
        }

        return winners.stream()
                .map(Candidate::getName)
                .collect(Collectors.joining(", "));
    }
}