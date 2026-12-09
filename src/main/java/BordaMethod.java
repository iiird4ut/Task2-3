import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BordaMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        Tally<Candidate> tally = new Tally<>(election.getCandidates());

        for (Ballot ballot : election.getBallots()) {
            List<Candidate> preferences = ballot.getPreferences();

            for (int i = 0; i < preferences.size(); i++) {
                tally.add(preferences.get(i), preferences.size() - 1 - i);
            }
        }

        Map<Candidate, Integer> scores = tally.asMap();
        List<Candidate> winners = tally.getLeaders();

        List<VotingRound> rounds = new ArrayList<>();

        rounds.add(new VotingRound("Итоговый подсчёт", scores, winners));

        return new VotingResult(scores, winners, rounds);
    }
}