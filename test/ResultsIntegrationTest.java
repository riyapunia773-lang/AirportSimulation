
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ResultsIntegrationTest {

    @Test
    void simulationResultsShouldBeSavedAfterSimulation() throws Exception {

        // Arrange: create simulation components
        SimulationConfig config = new SimulationConfig();
        SimulationEngine engine = new SimulationEngine(config);
        SimulationMetrics metrics = new SimulationMetrics();
        PassengerGenerator generator = new PassengerGenerator();

        Path csvFile = Files.createTempFile(
                "airport-integration-test", ".csv");

        try {
            // Act: generate passengers and run simulation
            generator.generatePassengers(engine, config);

            while (!engine.isFinished()) {
                metrics.step(engine);
            }

            // Save completed simulation results
            SimulationResults results =
                    new SimulationResults(engine, metrics);

            boolean saved = results.saveToCsv(csvFile);

            // Assert: verify integration results
            assertTrue(saved, "Results should be saved successfully");

            String csvContent = Files.readString(csvFile);

            assertTrue(csvContent.contains("SimulationTime"));
            assertTrue(csvContent.contains("CompletedPassengers"));
            assertTrue(csvContent.contains("Security Check"));

            assertTrue(engine.getCompletedPassengers() > 0);

        } finally {
            Files.deleteIfExists(csvFile);
        }
    }

    @Test
    void sameSimulationResultsShouldNotBeSavedTwice() throws Exception {

        SimulationConfig config = new SimulationConfig();
        SimulationEngine engine = new SimulationEngine(config);
        SimulationMetrics metrics = new SimulationMetrics();
        PassengerGenerator generator = new PassengerGenerator();

        Path csvFile = Files.createTempFile(
                "airport-duplicate-test", ".csv");

        try {
            generator.generatePassengers(engine, config);

            while (!engine.isFinished()) {
                metrics.step(engine);
            }

            SimulationResults results =
                    new SimulationResults(engine, metrics);

            assertTrue(results.saveToCsv(csvFile));

            // Attempt to save the same results again
            assertFalse(results.saveToCsv(csvFile));

        } finally {
            Files.deleteIfExists(csvFile);
        }
    }
}
