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

        Candidate winner = null;
        int maxScore = -1;

        for (Candidate candidate : election.getCandidates()) {
            int score = scores.get(candidate);

            if (score > maxScore) {
                maxScore = score;
                winner = candidate;
            }
        }

        return new VotingResult(scores, winner);
    }
}
