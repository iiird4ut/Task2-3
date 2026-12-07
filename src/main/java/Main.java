
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        List<Candidate> candidates = new ArrayList<>();

        candidates.add(new Candidate("Александр"));
        candidates.add(new Candidate("Мария"));
        candidates.add(new Candidate("Иван"));

        Election election = new Election(
                "Центральный округ",
                candidates
        );

        int voterCount = readInt(
                scanner,
                "Введите количество избирателей: ",
                1,
                100
        );

        for (int i = 0; i < voterCount; i++) {
            System.out.println("\nИзбиратель №" + (i + 1));

            List<Candidate> preferences = new ArrayList<>();

            System.out.println("Укажите предпочтения кандидатов:");

            for (int j = 0; j < candidates.size(); j++) {
                System.out.println(
                        (j + 1) + ". " + candidates.get(j).getName()
                );
            }

            for (int j = 0; j < candidates.size(); j++) {
                while (true) {
                    int choice = readInt(
                            scanner,
                            "Место №" + (j + 1) + ": ",
                            1,
                            candidates.size()
                    );

                    Candidate selected = candidates.get(choice - 1);

                    if (preferences.contains(selected)) {
                        System.out.println(
                                "Этот кандидат уже выбран. Выберите другого."
                        );
                    } else {
                        preferences.add(selected);
                        break;
                    }
                }
            }

            Voter voter = new Voter(
                    "Участник №" + (i + 1),
                    preferences
            );

            election.addBallot(new Ballot(voter));
        }

        System.out.println("\nВыберите метод голосования:");
        System.out.println("1. Относительное большинство");
        System.out.println("2. Метод Борда");
        System.out.println("3. Два тура");
        System.out.println("4. Метод Кондорсе");
        System.out.println("5. Передаваемый голос (STV)");

        int choice = readInt(scanner, "Ваш выбор: ", 1, 5);

        VotingMethod method;

        if (choice == 1) {
            method = new MajorityMethod();
        } else if (choice == 2) {
            method = new BordaMethod();
        } else if (choice == 3) {
            method = new TwoRoundMethod();
        } else if (choice == 4) {
            method = new CondorcetMethod();
        } else {
            method = new STVMethod();
        }

        VotingResult result = election.calculateResult(method);

        System.out.println("\nРЕЗУЛЬТАТЫ ГОЛОСОВАНИЯ");

        for (VotingRound round : result.getRounds()) {
            System.out.println("\n" + round.getName());

            for (Candidate candidate : candidates) {
                int score = round.getScores().get(candidate);

                System.out.println(
                        candidate.getName() + ": " + score
                );
            }

            System.out.println("Победители тура:");

            for (Candidate winner : round.getWinners()) {
                System.out.println(winner.getName());
            }
        }

        System.out.println("\nИТОГОВЫЙ РЕЗУЛЬТАТ");

        if (result.getWinners().isEmpty()) {
            System.out.println("Победитель не определён");
        } else {
            for (Candidate winner : result.getWinners()) {
                System.out.println("Победитель: " + winner.getName());
            }
        }

        System.out.println("\nЖУРНАЛ СОБЫТИЙ");

        for (VotingEvent event : election.getEvents()) {
            System.out.println(event.getDescription());
        }

        scanner.close();
    }

    public static int readInt(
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
                        "Введите число от " + min + " до " + max
                );

            } catch (NumberFormatException e) {
                System.out.println("Введите целое число");
            }
        }
    }
}
