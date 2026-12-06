import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Stores simulation time and completed passenger counts in a CSV file.
 */
public class CSVStorage {

    /**
     * Saves simulation time and completed passengers.
     * @param time simulation time
     * @param passengers completed passengers
     */
    public void saveResults(double time, int passengers) {

        File file = new File("simulation_results.csv");
        boolean emptyFile = file.length() == 0;

        try (FileWriter writer = new FileWriter(file, true)) {

            if (emptyFile) {
                writer.write("SimulationTime,CompletedPassengers\n");
            }

            writer.write(time + "," + passengers + "\n");

            System.out.println("Results saved successfully.");

        } catch (IOException e) {
            System.out.println("Error saving results.");
        }
    }
}