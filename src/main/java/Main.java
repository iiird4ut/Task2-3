import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private static final Path DEFAULT_JSON_PATH =
            Path.of("data", "election.json");

    private static final Path PROTOCOLS_PATH = Path.of("protocols");

    private static final int PROTOCOL_THREADS = 3;

    private static final int SEARCH_THREADS = 4;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("СИСТЕМА ГОЛОСОВАНИЯ");
        System.out.println("1. Создать новые выборы");
        System.out.println("2. Загрузить выборы из JSON");
        System.out.println("3. Найти выборы с максимальным расхождением методов");
        System.out.println("4. Проверить методы на монотонность");

        int action = readInt(scanner, "Выберите действие: ", 1, 4);

        if (action == 4) {
            checkMonotonicity(scanner);
            scanner.close();
            return;
        }

        Election election;

        if (action == 1) {
            election = createElection(scanner);
            collectBallots(scanner, election);
        } else if (action == 2) {
            election = loadElection(scanner);

            if (election == null) {
                scanner.close();
                return;
            }
        } else {
            election = searchElection(scanner);
        }

        System.out.println("\nОкруг: " + election.getDistrictName());
        System.out.println("Кандидатов: " + election.getCandidates().size());
        System.out.println("Бюллетеней: " + election.getBallots().size());

        List<String> methodNames = VotingMethodFactory.getMethodNames();

        System.out.println("\nВЫБОР МЕТОДА ГОЛОСОВАНИЯ");

        for (int i = 0; i < methodNames.size(); i++) {
            System.out.println((i + 1) + ". " + methodNames.get(i));
        }

        int methodChoice = readInt(
                scanner,
                "Выберите метод: ",
                1,
                methodNames.size()
        );

        String selectedMethodName = methodNames.get(methodChoice - 1);

        VotingMethod method =
                VotingMethodFactory.create(selectedMethodName);

        VotingResult selectedResult = election.calculateResult(method);

        printResult(
                "ВЫБРАННЫЙ МЕТОД: " + selectedMethodName,
                selectedResult,
                election.getCandidates()
        );

        VotingComparison comparison = new VotingComparison();

        Map<String, VotingResult> comparisonResults =
                comparison.compareByMethod(election);

        System.out.println("\nСРАВНЕНИЕ ВСЕХ МЕТОДОВ");
        System.out.printf("%-30s | %s%n", "Метод", "Победитель");
        System.out.println("-----------------------------------------------");

        for (Map.Entry<String, VotingResult> entry
                : comparisonResults.entrySet()) {
            System.out.printf(
                    "%-30s | %s%n",
                    entry.getKey(),
                    getWinnerNames(entry.getValue().getWinners())
            );
        }

        System.out.println("\nГРУППИРОВКА ПО КОЛИЧЕСТВУ ПОБЕДИТЕЛЕЙ");

        Map<Integer, List<String>> groupedMethods =
                comparison.groupByWinnerCount(comparisonResults);

        for (Map.Entry<Integer, List<String>> entry
                : groupedMethods.entrySet()) {
            System.out.println(
                    "Победителей: " + entry.getKey()
                            + " — " + entry.getValue()
            );
        }

        System.out.println("\nРАЗДЕЛЕНИЕ МЕТОДОВ ПО НАЛИЧИЮ ПОБЕДИТЕЛЯ");

        Map<Boolean, List<String>> partitionedMethods =
                comparison.partitionByHasWinner(comparisonResults);

        System.out.println(
                "Победитель найден: " + partitionedMethods.get(true)
        );

        System.out.println(
                "Победитель не найден: " + partitionedMethods.get(false)
        );

        System.out.println("\nОБЩАЯ СТАТИСТИКА");

        int totalWinnerCount =
                comparison.getTotalWinnerCount(comparisonResults);

        System.out.println(
                "Общее количество победителей во всех методах: "
                        + totalWinnerCount
        );

        System.out.println("\nПРОТОКОЛЫ ОСТАЛЬНЫХ МЕТОДОВ");

        for (Map.Entry<String, VotingResult> entry
                : comparisonResults.entrySet()) {
            if (!entry.getKey().equals(selectedMethodName)) {
                printResult(
                        entry.getKey(),
                        entry.getValue(),
                        election.getCandidates()
                );
            }
        }

        printJournal(election);

        exportProtocols(election);

        saveElection(scanner, election);

        scanner.close();
    }

    private static Election createElection(Scanner scanner) {
        return new Election("Центральный округ", createCandidates());
    }

    private static List<Candidate> createCandidates() {
        List<Candidate> candidates = new ArrayList<>();

        candidates.add(new Candidate("Александр"));
        candidates.add(new Candidate("Мария"));
        candidates.add(new Candidate("Иван"));

        return candidates;
    }

    private static Election searchElection(Scanner scanner) {
        int voterCount = readInt(
                scanner,
                "Введите количество избирателей: ",
                1,
                1000
        );

        int attempts = readInt(
                scanner,
                "Введите количество попыток: ",
                1,
                100000
        );

        int seed = readInt(scanner, "Введите seed: ", 0, Integer.MAX_VALUE);

        DivergenceResult result = new DivergenceSearch(
                createCandidates(),
                voterCount
        ).search(seed, attempts, SEARCH_THREADS);

        System.out.println(
                "\nРасхождение методов: " + result.getDivergence()
                        + " из " + VotingMethodFactory.getMethodNames().size()
        );
        System.out.println("Seed найденного набора: " + result.getSeed());

        return result.getElection();
    }

    private static void checkMonotonicity(Scanner scanner) {
        List<Candidate> candidates = createCandidates();

        int voterCount = readInt(
                scanner,
                "Введите количество избирателей: ",
                1,
                1000
        );

        int attempts = readInt(
                scanner,
                "Введите количество попыток: ",
                1,
                10000
        );

        int seed = readInt(scanner, "Введите seed: ", 0, Integer.MAX_VALUE);

        System.out.println("\nПРОВЕРКА МОНОТОННОСТИ");

        for (String name : VotingMethodFactory.getMethodNames()) {
            Optional<MonotonicityViolation> violation =
                    MonotonicityChecker.searchViolation(
                            VotingMethodFactory.create(name),
                            candidates,
                            voterCount,
                            seed,
                            attempts
                    );

            if (violation.isPresent()) {
                MonotonicityViolation found = violation.get();

                System.out.println(
                        name + ": нарушение. Победитель "
                                + found.getWinner().getName()
                                + " проиграл после повышения в бюллетене №"
                                + found.getBallotNumber()
                                + ", новые победители: "
                                + getWinnerNames(found.getNewWinners())
                );
            } else {
                System.out.println(name + ": нарушений не найдено");
            }
        }
    }

    private static void collectBallots(
            Scanner scanner,
            Election election
    ) {
        List<Candidate> candidates = election.getCandidates();

        int voterCount = readInt(
                scanner,
                "Введите количество избирателей: ",
                1,
                100
        );

        for (int i = 0; i < voterCount; i++) {
            System.out.println("\nИзбиратель №" + (i + 1));

            List<Candidate> preferences = new ArrayList<>();

            for (int j = 0; j < candidates.size(); j++) {
                System.out.println(
                        "\nВыберите кандидата на место №" + (j + 1)
                );

                for (int k = 0; k < candidates.size(); k++) {
                    System.out.println(
                            (k + 1) + ". " + candidates.get(k).getName()
                    );
                }

                while (true) {
                    int choice = readInt(
                            scanner,
                            "Ваш выбор: ",
                            1,
                            candidates.size()
                    );

                    Candidate candidate = candidates.get(choice - 1);

                    if (preferences.contains(candidate)) {
                        System.out.println(
                                "Этот кандидат уже выбран. Выберите другого."
                        );
                    } else {
                        preferences.add(candidate);
                        break;
                    }
                }
            }

            Voter voter = new Voter(
                    "Избиратель " + (i + 1),
                    preferences
            );

            election.addBallot(new Ballot(voter));
        }
    }

    private static Election loadElection(Scanner scanner) {
        System.out.print(
                "Введите путь к JSON-файлу "
                        + "(Enter — " + DEFAULT_JSON_PATH + "): "
        );

        String input = scanner.nextLine().trim();

        Path path = input.isEmpty()
                ? DEFAULT_JSON_PATH
                : Path.of(input);

        try {
            Election election = ElectionJsonStorage.load(path);

            System.out.println("Выборы успешно загружены.");

            return election;

        } catch (IOException | IllegalArgumentException exception) {
            System.out.println(
                    "Не удалось загрузить выборы: "
                            + exception.getMessage()
            );

            return null;
        }
    }

    private static void saveElection(
            Scanner scanner,
            Election election
    ) {
        System.out.print(
                "\nСохранить выборы в JSON? (да/нет): "
        );

        String answer = scanner.nextLine().trim();

        if (!answer.equalsIgnoreCase("да")
                && !answer.equalsIgnoreCase("д")
                && !answer.equalsIgnoreCase("yes")
                && !answer.equalsIgnoreCase("y")) {
            return;
        }

        System.out.print(
                "Введите путь к файлу "
                        + "(Enter — " + DEFAULT_JSON_PATH + "): "
        );

        String input = scanner.nextLine().trim();

        Path path = input.isEmpty()
                ? DEFAULT_JSON_PATH
                : Path.of(input);

        try {
            ElectionJsonStorage.save(election, path);

            System.out.println(
                    "Выборы успешно сохранены: " + path
            );

        } catch (IOException | IllegalArgumentException exception) {
            System.out.println(
                    "Ошибка сохранения: " + exception.getMessage()
            );
        }
    }

    private static void printJournal(Election election) {
        System.out.println("\nЖУРНАЛ СОБЫТИЙ");

        for (VotingEvent event : election.getEvents()) {
            System.out.println(
                    "[" + event.getType() + "] "
                            + event.getDescription()
            );
        }
    }

    private static void exportProtocols(Election election) {
        System.out.println("\nЗАПИСЬ ПРОТОКОЛОВ");

        try {
            Map<String, Path> files = ProtocolExporter.export(
                    election,
                    PROTOCOLS_PATH,
                    PROTOCOL_THREADS
            );

            for (Map.Entry<String, Path> entry : files.entrySet()) {
                System.out.println(entry.getKey() + " — " + entry.getValue());
            }
        } catch (IOException | IllegalStateException exception) {
            System.out.println(
                    "Не удалось записать протоколы: " + exception.getMessage()
            );
        }
    }

    private static void printResult(
            String title,
            VotingResult result,
            List<Candidate> candidates
    ) {
        System.out.println("\n" + title);

        for (VotingRound round : result.getRounds()) {
            System.out.println("\n" + round.getName());

            for (Candidate candidate : candidates) {
                System.out.println(
                        candidate.getName() + ": "
                                + round.getScores().get(candidate)
                );
            }

            System.out.println(
                    "Победители тура: "
                            + getWinnerNames(round.getWinners())
            );
        }

        System.out.println(
                "Итоговый результат: "
                        + getWinnerNames(result.getWinners())
        );
    }

    private static String getWinnerNames(List<Candidate> winners) {
        if (winners.isEmpty()) {
            return "Не определён";
        }

        StringBuilder result = new StringBuilder();

        for (Candidate candidate : winners) {
            if (result.length() > 0) {
                result.append(", ");
            }

            result.append(candidate.getName());
        }

        return result.toString();
    }

    private static int readInt(
            Scanner scanner,
            String message,
            int min,
            int max
    ) {
        while (true) {
            System.out.print(message);

            String input = scanner.nextLine();

            try {
                int number = Integer.parseInt(input);

                if (number >= min && number <= max) {
                    return number;
                }

                System.out.println(
                        "Введите число от " + min + " до " + max + "."
                );

            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }
}