import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MonotonicityChecker {

    private MonotonicityChecker() {
    }

    public static Optional<MonotonicityViolation> findViolation(
            VotingMethod method,
            Election election
    ) {
        if (method == null || election == null) {
            throw new IllegalArgumentException("Метод и выборы не могут быть null");
        }

        List<Candidate> winners = method.calculate(election).getWinners();

        if (winners.size() != 1) {
            return Optional.empty();
        }

        Candidate winner = winners.get(0);
        List<Ballot> ballots = election.getBallots();

        for (int i = 0; i < ballots.size(); i++) {
            List<Candidate> preferences = ballots.get(i).getPreferences();
            int position = preferences.indexOf(winner);

            for (int target = position - 1; target >= 0; target--) {
                List<Candidate> changed = new ArrayList<>(preferences);

                changed.remove(winner);
                changed.add(target, winner);

                Election modified = replaceBallot(election, i, changed);
                List<Candidate> newWinners = method.calculate(modified).getWinners();

                if (!newWinners.contains(winner)) {
                    return Optional.of(new MonotonicityViolation(
                            winner,
                            i + 1,
                            changed,
                            newWinners
                    ));
                }
            }
        }

        return Optional.empty();
    }

    public static Optional<MonotonicityViolation> searchViolation(
            VotingMethod method,
            List<Candidate> candidates,
            int voterCount,
            long baseSeed,
            int attempts
    ) {
        if (method == null || candidates == null) {
            throw new IllegalArgumentException("Метод и кандидаты не могут быть null");
        }

        if (voterCount < 1 || attempts < 1) {
            throw new IllegalArgumentException(
                    "Число избирателей и попыток должно быть положительным"
            );
        }

        for (int i = 0; i < attempts; i++) {
            Election election = new Election("Округ проверки", candidates);

            for (Voter voter : new VoterGenerator(baseSeed + i).generate(candidates, voterCount)) {
                election.addBallot(new Ballot(voter));
            }

            Optional<MonotonicityViolation> violation = findViolation(method, election);

            if (violation.isPresent()) {
                return violation;
            }
        }

        return Optional.empty();
    }

    private static Election replaceBallot(
            Election election,
            int index,
            List<Candidate> preferences
    ) {
        Election modified = new Election(
                election.getDistrictName(),
                election.getCandidates()
        );

        List<Ballot> ballots = election.getBallots();

        for (int i = 0; i < ballots.size(); i++) {
            if (i == index) {
                Voter voter = new Voter(ballots.get(i).getVoter().getName(), preferences);

                modified.addBallot(new Ballot(voter));
            } else {
                modified.addBallot(ballots.get(i));
            }
        }

        return modified;
    }
}