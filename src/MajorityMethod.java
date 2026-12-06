import java.util.HashMap;
import java.util.Map;

public class MajorityMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        Map<Candidate, Integer> scores = new HashMap<>();

        for (Candidate candidate : election.getCandidates()) {
            scores.put(candidate, 0);
        }

        for (Ballot ballot : election.getBallots()) {
            Candidate first = ballot.getPreferences().get(0);
            scores.put(first, scores.get(first) + 1);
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