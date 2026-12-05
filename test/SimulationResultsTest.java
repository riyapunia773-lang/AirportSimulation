
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SimulationResultsTest {

    @Test
    void resultsShouldBeSavedToCsv() throws Exception {
        SimulationConfig config = new SimulationConfig();
        SimulationEngine engine = new SimulationEngine(config);
        SimulationMetrics metrics = new SimulationMetrics();

        Path file = Files.createTempFile(
                "simulation-results", ".csv");

        try {
            SimulationResults results =
                    new SimulationResults(engine, metrics);

            boolean saved = results.saveToCsv(file);

            assertTrue(saved);
            assertTrue(Files.readString(file)
                    .contains("SimulationTime"));

        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void duplicateResultsShouldNotBeSaved() throws Exception {
        SimulationConfig config = new SimulationConfig();
        SimulationEngine engine = new SimulationEngine(config);
        SimulationMetrics metrics = new SimulationMetrics();

        Path file = Files.createTempFile(
                "simulation-results", ".csv");

        try {
            SimulationResults results =
                    new SimulationResults(engine, metrics);

            assertTrue(results.saveToCsv(file));
            assertFalse(results.saveToCsv(file));

        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    void nullFilePathShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        SimulationEngine engine = new SimulationEngine(config);
        SimulationMetrics metrics = new SimulationMetrics();

        SimulationResults results =
                new SimulationResults(engine, metrics);

        assertThrows(
                IllegalArgumentException.class,
                () -> results.saveToCsv(null)
        );
    }
}
