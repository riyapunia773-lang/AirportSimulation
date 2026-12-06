/**
 * Tests CSV storage by saving sample simulation results to a CSV file.
 */
public class CSVStorageTest {

    /**
     * Runs a sample CSV storage test.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        CSVStorage storage = new CSVStorage();

        storage.saveResults(150.0, 80);
    }
}