
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TwoRoundMethod implements VotingMethod {

    @Override
    public VotingResult calculate(Election election) {
        List<Candidate> candidates = election.getCandidates();
        List<Ballot> ballots = election.getBallots();

        if (candidates.size() < 2) {
            throw new IllegalArgumentException(
                    "Для голосования в два тура нужны минимум два кандидата"
            );
        }

        if (ballots.isEmpty()) {
            throw new IllegalStateException("Нет бюллетеней для подсчёта");
        }

        Map<Candidate, Integer> firstRoundScores = new HashMap<>();

        for (Candidate candidate : candidates) {
            firstRoundScores.put(candidate, 0);
        }

        for (Ballot ballot : ballots) {
            Candidate firstChoice = ballot.getPreferences().get(0);

            firstRoundScores.put(
                    firstChoice,
                    firstRoundScores.get(firstChoice) + 1
            );
        }

        List<Candidate> firstRoundWinners = new ArrayList<>();

        for (Candidate candidate : candidates) {
            if (firstRoundScores.get(candidate) > ballots.size() / 2.0) {
                firstRoundWinners.add(candidate);
            }
        }

        List<VotingRound> rounds = new ArrayList<>();

        if (!firstRoundWinners.isEmpty()) {
            rounds.add(new VotingRound(
                    "Первый тур",
                    firstRoundScores,
                    firstRoundWinners
            ));

            return new VotingResult(
                    firstRoundScores,
                    firstRoundWinners,
                    rounds
            );
        }

        List<Candidate> finalists = new ArrayList<>(candidates);

        finalists.sort(
                Comparator.comparingInt(
                                (Candidate candidate) -> firstRoundScores.get(candidate)
                        )
                        .reversed()
                        .thenComparing(Candidate::getName)
        );

        finalists = new ArrayList<>(finalists.subList(0, 2));

        rounds.add(new VotingRound(
                "Первый тур",
                firstRoundScores,
                finalists
        ));

        Map<Candidate, Integer> secondRoundScores = new HashMap<>();

        for (Candidate candidate : candidates) {
            secondRoundScores.put(candidate, 0);
        }

        for (Ballot ballot : ballots) {
            List<Candidate> preferences = ballot.getPreferences();

            int firstIndex = preferences.indexOf(finalists.get(0));
            int secondIndex = preferences.indexOf(finalists.get(1));

            Candidate preferredFinalist;

            if (firstIndex < secondIndex) {
                preferredFinalist = finalists.get(0);
            } else {
                preferredFinalist = finalists.get(1);
            }

            secondRoundScores.put(
                    preferredFinalist,
                    secondRoundScores.get(preferredFinalist) + 1
            );
        }

        int maxScore = 0;

        for (Candidate candidate : finalists) {
            maxScore = Math.max(
                    maxScore,
                    secondRoundScores.get(candidate)
            );
        }

        List<Candidate> winners = new ArrayList<>();

        for (Candidate candidate : finalists) {
            if (secondRoundScores.get(candidate) == maxScore) {
                winners.add(candidate);
            }
        }

        rounds.add(new VotingRound(
                "Второй тур",
                secondRoundScores,
                winners
        ));

        return new VotingResult(
                secondRoundScores,
                winners,
                rounds
        );
    }
}
