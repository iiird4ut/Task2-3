import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BordaMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        Map<Candidate, Integer> scores = new HashMap<>();

        for (Candidate candidate : election.getCandidates()) {
            scores.put(candidate, 0);
        }

        for (Ballot ballot : election.getBallots()) {
            List<Candidate> preferences = ballot.getPreferences();

            for (int i = 0; i < preferences.size(); i++) {
                Candidate candidate = preferences.get(i);
                int points = preferences.size() - 1 - i;

                scores.put(candidate, scores.get(candidate) + points);
            }
        }

        int maxScore = -1;

        for (Candidate candidate : election.getCandidates()) {
            int score = scores.get(candidate);

            if (score > maxScore) {
                maxScore = score;
            }
        }

        List<Candidate> winners = new ArrayList<>();

        for (Candidate candidate : election.getCandidates()) {
            if (scores.get(candidate) == maxScore) {
                winners.add(candidate);
            }
        }

        List<VotingRound> rounds = new ArrayList<>();

        rounds.add(new VotingRound("Итоговый подсчёт", scores, winners));

        return new VotingResult(scores, winners, rounds);
    }
}