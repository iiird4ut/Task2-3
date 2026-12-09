import java.util.List;

public class Election {
    private final District district;
    private final VotingJournal journal;

    public Election(String districtName, List<Candidate> candidates) {
        this.district = new District(districtName, candidates);
        this.journal = new VotingJournal();
    }

    public void addBallot(Ballot ballot) {
        district.addBallot(ballot);

        journal.addEvent(
                VotingEvent.ballotAdded(district.getBallots().size(), ballot)
        );
    }

    public VotingResult calculateResult(VotingMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Метод голосования не может быть null");
        }

        VotingResult result = method.calculate(this);

        journal.addEvent(
                VotingEvent.resultCalculated(
                        method.getClass().getSimpleName(),
                        result.getWinners()
                )
        );

        return result;
    }

    public List<Candidate> getCandidates() {
        return district.getCandidates();
    }

    public List<Ballot> getBallots() {
        return district.getBallots();
    }

    public List<VotingEvent> getEvents() {
        return journal.getEvents();
    }

    public String getDistrictName() {
        return district.getName();
    }

    public void addEvent(VotingEvent event) {
        journal.addEvent(event);
    }

    public Election replay() {
        return ElectionReplay.replay(
                getDistrictName(),
                getCandidates(),
                getEvents()
        );
    }

    void restoreEvents(List<VotingEvent> events) {
        journal.replaceEvents(events);
    }
}