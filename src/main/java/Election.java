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

        VotingEvent event = new VotingEvent(
                "Добавлен бюллетень №" + district.getBallots().size()
        );

        journal.addEvent(event);
    }

    public VotingResult calculateResult(VotingMethod method) {
        if (method == null) {
            throw new IllegalArgumentException("Метод голосования не может быть null");
        }

        VotingResult result = method.calculate(this);

        journal.addEvent(new VotingEvent("Подсчёт голосов завершён"));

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
}