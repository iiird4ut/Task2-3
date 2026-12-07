import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CondorcetMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        List<Candidate> candidates = election.getCandidates();
        List<Ballot> ballots = election.getBallots();

        if (candidates.size() < 2) {
            throw new IllegalArgumentException(
                    "Для метода Кондорсе нужны минимум два кандидата"
            );
        }

        if (ballots.isEmpty()) {
            throw new IllegalStateException(
                    "Нет бюллетеней для подсчёта"
            );
        }

        Map<Candidate, Integer> scores = new HashMap<>();

        for (Candidate candidate : candidates) {
            scores.put(candidate, 0);
        }

        List<VotingRound> rounds = new ArrayList<>();

        for (int i = 0; i < candidates.size(); i++) {
            for (int j = i + 1; j < candidates.size(); j++) {
                Candidate first = candidates.get(i);
                Candidate second = candidates.get(j);

                int firstVotes = 0;
                int secondVotes = 0;

                for (Ballot ballot : ballots) {
                    List<Candidate> preferences = ballot.getPreferences();

                    int firstIndex = preferences.indexOf(first);
                    int secondIndex = preferences.indexOf(second);

                    if (firstIndex < secondIndex) {
                        firstVotes++;
                    } else {
                        secondVotes++;
                    }
                }

                Map<Candidate, Integer> pairScores = new HashMap<>();

                for (Candidate candidate : candidates) {
                    pairScores.put(candidate, 0);
                }

                pairScores.put(first, firstVotes);
                pairScores.put(second, secondVotes);

                List<Candidate> pairWinners = new ArrayList<>();

                if (firstVotes > secondVotes) {
                    scores.put(first, scores.get(first) + 1);
                    pairWinners.add(first);
                } else if (secondVotes > firstVotes) {
                    scores.put(second, scores.get(second) + 1);
                    pairWinners.add(second);
                }

                rounds.add(new VotingRound(
                        first.getName() + " против " + second.getName(),
                        pairScores,
                        pairWinners
                ));
            }
        }

        List<Candidate> winners = new ArrayList<>();

        for (Candidate candidate : candidates) {
            if (scores.get(candidate) == candidates.size() - 1) {
                winners.add(candidate);
            }
        }

        return new VotingResult(scores, winners, rounds);
    }
}
