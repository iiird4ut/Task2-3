
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        List<Candidate> candidates = new ArrayList<>();
        candidates.add(new Candidate("Александр"));
        candidates.add(new Candidate("Мария"));
        candidates.add(new Candidate("Иван"));

        Election election = new Election("Центральный округ", candidates);

        System.out.println("СИСТЕМА ГОЛОСОВАНИЯ");
        System.out.println("Округ: Центральный округ");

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
                System.out.println("Выберите кандидата на место №" + (j + 1));

                for (int k = 0; k < candidates.size(); k++) {
                    System.out.println((k + 1) + ". " + candidates.get(k).getName());
                }

                while (true) {
                    int choice = readInt(scanner, "Ваш выбор: ", 1, candidates.size());
                    Candidate candidate = candidates.get(choice - 1);

                    if (preferences.contains(candidate)) {
                        System.out.println("Этот кандидат уже выбран. Выберите другого.");
                    } else {
                        preferences.add(candidate);
                        break;
                    }
                }
            }

            Voter voter = new Voter("Избиратель " + (i + 1), preferences);
            election.addBallot(new Ballot(voter));
        }

        System.out.println("\nВЫБОР МЕТОДА ГОЛОСОВАНИЯ");
        System.out.println("1. Относительное большинство");
        System.out.println("2. Два тура");
        System.out.println("3. Метод Борда");
        System.out.println("4. Метод Кондорсе");
        System.out.println("5. Передаваемый голос (STV)");

        int methodChoice = readInt(scanner, "Выберите метод: ", 1, 5);

        VotingMethod method;

        switch (methodChoice) {
            case 1:
                method = new MajorityMethod();
                break;
            case 2:
                method = new TwoRoundMethod();
                break;
            case 3:
                method = new BordaMethod();
                break;
            case 4:
                method = new CondorcetMethod();
                break;
            case 5:
                method = new STVMethod();
                break;
            default:
                throw new IllegalStateException("Неизвестный метод голосования");
        }

        VotingResult result = election.calculateResult(method);

        printResult("ВЫБРАННЫЙ МЕТОД", result, candidates);

        VotingComparison comparison = new VotingComparison();

        Map<String, VotingResult> comparisonResults =
                comparison.compareByMethod(election);

        System.out.println("\nСРАВНЕНИЕ ВСЕХ МЕТОДОВ");
        System.out.printf("%-30s | %s%n", "Метод", "Победитель");
        System.out.println("-----------------------------------------------");

        for (Map.Entry<String, VotingResult> entry : comparisonResults.entrySet()) {
            System.out.printf(
                    "%-30s | %s%n",
                    entry.getKey(),
                    getWinnerNames(entry.getValue().getWinners())
            );
        }

        System.out.println("\nГРУППИРОВКА ПО КОЛИЧЕСТВУ ПОБЕДИТЕЛЕЙ");

        Map<Integer, List<String>> groupedMethods =
                comparison.groupByWinnerCount(comparisonResults);

        for (Map.Entry<Integer, List<String>> entry : groupedMethods.entrySet()) {
            System.out.println(
                    "Победителей: " + entry.getKey() +
                            " — " + entry.getValue()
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
                "Общее количество победителей во всех методах: " +
                        totalWinnerCount
        );

        System.out.println("\nПРОТОКОЛЫ ОСТАЛЬНЫХ МЕТОДОВ");

        String selectedMethodName =
                comparison.getMethodNames().get(methodChoice - 1);

        for (Map.Entry<String, VotingResult> entry : comparisonResults.entrySet()) {
            if (!entry.getKey().equals(selectedMethodName)) {
                printResult(
                        entry.getKey(),
                        entry.getValue(),
                        candidates
                );
            }
        }

        System.out.println("\nЖУРНАЛ СОБЫТИЙ");

        for (VotingEvent event : election.getEvents()) {
            System.out.println(event.getDescription());
        }

        scanner.close();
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
                        candidate.getName() + ": " +
                                round.getScores().get(candidate)
                );
            }

            System.out.println(
                    "Победители тура: " + getWinnerNames(round.getWinners())
            );
        }

        System.out.println(
                "Итоговый результат: " + getWinnerNames(result.getWinners())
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

            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }
}
