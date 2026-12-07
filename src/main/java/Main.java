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

        System.out.println("=== СИСТЕМА ГОЛОСОВАНИЯ ===");

        System.out.println("\nКандидаты:");

        for (int i = 0; i < candidates.size(); i++) {
            System.out.println((i + 1) + ". " + candidates.get(i).getName());
        }

        int voterCount = readInt(scanner, "\nКоличество участников: ", 1, Integer.MAX_VALUE);

        for (int i = 0; i < voterCount; i++) {
            System.out.println("\nУчастник №" + (i + 1));

            List<Candidate> preferences = new ArrayList<>();

            for (int j = 0; j < candidates.size(); j++) {
                while (true) {
                    int number = readInt(
                            scanner,
                            "Выберите кандидата на " + (j + 1) + "-е место: ",
                            1,
                            candidates.size()
                    );

                    Candidate candidate = candidates.get(number - 1);

                    if (preferences.contains(candidate)) {
                        System.out.println("Этот кандидат уже выбран.");
                    } else {
                        preferences.add(candidate);
                        break;
                    }
                }
            }

            Voter voter = new Voter("Участник №" + (i + 1), preferences);
            election.addBallot(new Ballot(voter));
        }

        System.out.println("\nВыберите метод подсчёта:");
        System.out.println("1. Метод большинства");
        System.out.println("2. Метод Борда");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 2);

        VotingMethod method;

        if (choice == 1) {
            method = new MajorityMethod();
        } else {
            method = new BordaMethod();
        }

        VotingResult result = election.calculateResult(method);

        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");

        Map<Candidate, Integer> scores = result.getScores();

        for (Candidate candidate : candidates) {
            System.out.println(
                    candidate.getName() + ": " + scores.get(candidate) + " баллов"
            );
        }

        System.out.println("\nПобедители:");

        for (Candidate winner : result.getWinners()) {
            System.out.println(winner.getName());
        }

        System.out.println("\n=== ЖУРНАЛ СОБЫТИЙ ===");

        for (VotingEvent event : election.getEvents()) {
            System.out.println(event.getDescription());
        }

        scanner.close();
    }

    private static int readInt(Scanner scanner, String message, int min, int max) {
        while (true) {
            System.out.print(message);

            try {
                int value = Integer.parseInt(scanner.nextLine());

                if (value >= min && value <= max) {
                    return value;
                }

                System.out.println("Введите число от " + min + " до " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }
}
