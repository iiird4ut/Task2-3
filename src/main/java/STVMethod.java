import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class STVMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        if (election == null) {
            throw new IllegalArgumentException("Выборы не могут быть null");
        }

        List<Candidate> candidates = election.getCandidates();
        List<Ballot> ballots = election.getBallots();

        if (ballots.isEmpty()) {
            throw new IllegalStateException("Нет бюллетеней для подсчёта");
        }

        List<Candidate> activeCandidates = new ArrayList<>(candidates);
        List<VotingRound> rounds = new ArrayList<>();

        int quota = ballots.size() / 2 + 1;
        int roundNumber = 1;

        while (true) {
            Map<Candidate, Integer> scores = new HashMap<>();

            for (Candidate candidate : candidates) {
                scores.put(candidate, 0);
            }

            for (Ballot ballot : ballots) {
                for (Candidate candidate : ballot.getPreferences()) {
                    if (activeCandidates.contains(candidate)) {
                        scores.put(candidate, scores.get(candidate) + 1);
                        break;
                    }
                }
            }

            for (Candidate candidate : activeCandidates) {
                if (scores.get(candidate) >= quota) {
                    List<Candidate> winners = new ArrayList<>();
                    winners.add(candidate);

                    rounds.add(new VotingRound(
                            "Раунд " + roundNumber,
                            scores,
                            winners
                    ));

                    return new VotingResult(scores, winners, rounds);
                }
            }

            if (activeCandidates.size() == 1) {
                Candidate winner = activeCandidates.get(0);

                List<Candidate> winners = new ArrayList<>();
                winners.add(winner);

                rounds.add(new VotingRound(
                        "Раунд " + roundNumber,
                        scores,
                        winners
                ));

                return new VotingResult(scores, winners, rounds);
            }

            Candidate eliminated = activeCandidates.get(0);

            for (Candidate candidate : activeCandidates) {
                if (scores.get(candidate) < scores.get(eliminated)) {
                    eliminated = candidate;
                }
            }

            rounds.add(new VotingRound(
                    "Раунд " + roundNumber + " — выбыл " + eliminated.getName(),
                    scores,
                    new ArrayList<>()
            ));

            activeCandidates.remove(eliminated);
            roundNumber++;
        }
    }
}