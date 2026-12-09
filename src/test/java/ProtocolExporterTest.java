import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ProtocolExporterTest {

    @TempDir
    Path tempDir;

    private Election createElection() {
        List<Candidate> candidates = List.of(
                new Candidate("А"),
                new Candidate("Б"),
                new Candidate("В")
        );

        Election election = new Election("Округ", candidates);

        for (Voter voter : new VoterGenerator(3).generate(candidates, 20)) {
            election.addBallot(new Ballot(voter));
        }

        return election;
    }

    @Test
    public void testExportCreatesFileForEachMethod() throws IOException {
        Map<String, Path> files = ProtocolExporter.export(
                createElection(),
                tempDir.resolve("protocols"),
                3
        );

        assertEquals(5, files.size());

        for (Path file : files.values()) {
            assertTrue(Files.exists(file));
            assertTrue(Files.size(file) > 0);
        }
    }

    @Test
    public void testFilesAreInMethodOrder() throws IOException {
        Map<String, Path> files = ProtocolExporter.export(
                createElection(),
                tempDir,
                4
        );

        assertEquals(
                VotingMethodFactory.getMethodNames(),
                new ArrayList<>(files.keySet())
        );
    }

    @Test
    public void testFileContainsProtocol() throws IOException {
        Map<String, Path> files = ProtocolExporter.export(
                createElection(),
                tempDir,
                2
        );

        String text = Files.readString(files.get("Борда"));

        assertTrue(text.startsWith("Метод: Борда"));
        assertTrue(text.contains("Округ: Округ"));
        assertTrue(text.contains("Бюллетеней: 20"));
        assertTrue(text.contains("Итоговый результат: "));
    }

    @Test
    public void testOneThreadAndManyThreadsGiveSameFiles() throws IOException {
        Election election = createElection();

        Map<String, Path> single = ProtocolExporter.export(
                election,
                tempDir.resolve("single"),
                1
        );

        Map<String, Path> many = ProtocolExporter.export(
                election,
                tempDir.resolve("many"),
                5
        );

        for (String name : VotingMethodFactory.getMethodNames()) {
            assertEquals(
                    Files.readString(single.get(name)),
                    Files.readString(many.get(name))
            );
        }
    }

    @Test
    public void testExportDoesNotChangeJournal() throws IOException {
        Election election = createElection();
        int eventCount = election.getEvents().size();

        ProtocolExporter.export(election, tempDir, 3);

        assertEquals(eventCount, election.getEvents().size());
    }

    @Test
    public void testExportOverwritesOldFiles() throws IOException {
        Election election = createElection();

        Map<String, Path> files = ProtocolExporter.export(election, tempDir, 2);

        Files.writeString(files.get("Борда"), "старый текст");

        ProtocolExporter.export(election, tempDir, 2);

        assertTrue(Files.readString(files.get("Борда")).startsWith("Метод: Борда"));
    }

    @Test
    public void testFormatProtocol() {
        Candidate a = new Candidate("А");
        Candidate b = new Candidate("Б");

        Election election = new Election("Округ", List.of(a, b));

        election.addBallot(new Ballot(new Voter("Иван", List.of(a, b))));

        VotingResult result = new MajorityMethod().calculate(election);

        String expected = "Метод: Относительное большинство\n"
                + "Округ: Округ\n"
                + "Бюллетеней: 1\n"
                + "\n"
                + "Итоговый подсчёт\n"
                + "А: 1\n"
                + "Б: 0\n"
                + "Победители тура: А\n"
                + "\n"
                + "Итоговый результат: А\n";

        assertEquals(
                expected,
                ProtocolExporter.formatProtocol(
                        "Относительное большинство",
                        election,
                        result
                )
        );
    }

    @Test
    public void testFormatProtocolWithoutWinner() {
        Election election = new Election("Округ", List.of(new Candidate("А")));

        VotingResult result = new VotingResult(
                new HashMap<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        String text = ProtocolExporter.formatProtocol("Кондорсе", election, result);

        assertTrue(text.endsWith("Итоговый результат: Не определён\n"));
    }

    @Test
    public void testExportWithoutBallots() {
        Election election = new Election("Округ", List.of(new Candidate("А"), new Candidate("Б")));

        assertThrows(
                IllegalStateException.class,
                () -> ProtocolExporter.export(election, tempDir, 2)
        );
    }

    @Test
    public void testInvalidArguments() {
        Election election = createElection();

        assertThrows(
                IllegalArgumentException.class,
                () -> ProtocolExporter.export(null, tempDir, 2)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> ProtocolExporter.export(election, null, 2)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> ProtocolExporter.export(election, tempDir, 0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> ProtocolExporter.formatProtocol(null, election, null)
        );
    }
}