
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Collects and saves detailed airport simulation results.
 */
public class SimulationResults {

    private static final String HEADER =
            "ResultID,SimulationTime,CompletedPassengers,"
                    + "ServicePoint,PassengersServed,TotalWaitingTime,"
                    + "TotalServiceTime,BusyTime,AverageWaitingTime";

    private final SimulationEngine engine;
    private final SimulationMetrics metrics;

    /**
     * Creates a simulation result collector.
     *
     * @param engine simulation engine
     * @param metrics simulation metrics
     */
    public SimulationResults(
            SimulationEngine engine,
            SimulationMetrics metrics) {

        if (engine == null || metrics == null) {
            throw new IllegalArgumentException(
                    "Engine and metrics cannot be null.");
        }

        this.engine = engine;
        this.metrics = metrics;
    }

    /**
     * Saves detailed results to a CSV file.
     *
     * @param filePath destination CSV file
     * @return true if saved, false if duplicate
     * @throws IOException if saving fails
     */
    public boolean saveToCsv(Path filePath) throws IOException {

        if (filePath == null) {
            throw new IllegalArgumentException(
                    "File path cannot be null.");
        }

        List<String> rows = createRows();
        String resultId = createResultId(rows);

        Path absolutePath = filePath.toAbsolutePath();

        if (absolutePath.getParent() != null) {
            Files.createDirectories(absolutePath.getParent());
        }

        List<String> existingRows = Files.exists(absolutePath)
                ? Files.readAllLines(absolutePath)
                : new ArrayList<>();

        for (String row : existingRows) {
            if (row.startsWith(resultId + ",")) {
                return false;
            }
        }

        boolean writeHeader = existingRows.isEmpty();

        try (var writer = Files.newBufferedWriter(
                absolutePath,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            if (writeHeader) {
                writer.write(HEADER);
                writer.newLine();
            }

            for (String row : rows) {
                writer.write(resultId + "," + row);
                writer.newLine();
            }
        }

        return true;
    }

    /**
     * Creates result rows for all four service points.
     *
     * @return list of CSV rows
     */
    private List<String> createRows() {

        List<String> rows = new ArrayList<>();

        for (int i = 0; i < 4; i++) {

            double waitingTime =
                    engine.getTotalWaitingTime(i);

            double serviceTime =
                    engine.getTotalServiceTime(i);

            double averageWaitingTime =
                    engine.getPassengersServed(i) > 0
                            ? waitingTime
                            / engine.getPassengersServed(i)
                            : 0.0;

            String row = engine.getCurrentTime() + ","
                    + engine.getCompletedPassengers() + ","
                    + engine.getServicePointName(i) + ","
                    + engine.getPassengersServed(i) + ","
                    + waitingTime + ","
                    + serviceTime + ","
                    + metrics.getBusyTime(i) + ","
                    + averageWaitingTime;

            rows.add(row);
        }

        return rows;
    }

    /**
     * Generates a SHA-256 identifier for the result.
     *
     * @param rows result rows
     * @return unique result fingerprint
     */
    private String createResultId(List<String> rows) {

        String data = String.join("\n", rows);

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    data.getBytes(
                            java.nio.charset.StandardCharsets.UTF_8));

            StringBuilder result = new StringBuilder();

            for (byte value : hash) {
                result.append(String.format("%02x", value));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 is not available.", e);
        }
    }
}
