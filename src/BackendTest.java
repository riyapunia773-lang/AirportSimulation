/**
 * Performs basic automated tests of the simulation engine.
 */
public class BackendTest {
    /**
     * Runs backend tests and displays their results.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SimulationConfig config = new SimulationConfig();

        config.numberOfPassengers = 10;
        config.baggageProbability = 1.0;

        SimulationEngine engine = new SimulationEngine(config);

        PassengerGenerator generator = new PassengerGenerator();

        generator.generatePassengers(engine, config);

        engine.run();

        System.out.println("\n--- TEST RESULTS ---");

        check("Kiosk test",
                engine.getPassengersServed(0) == 5);

        check("Counter test",
                engine.getPassengersServed(1) == 5);

        check("Baggage test",
                engine.getPassengersServed(2) == 10);

        check("Security test",
                engine.getPassengersServed(3) == 10);

        check("Completed passengers test",
                engine.getCompletedPassengers() == 10);

        check("Simulation finished test",
                engine.isFinished());

        for (int i = 0; i < 4; i++) {

            check("Empty queue test " + i,
                    engine.getQueueLength(i) == 0);

            check("Free service point test " + i,
                    !engine.isServiceBusy(i));
        }
    }
    /**
     * Checks a test condition and displays the result.
     *
     * @param name name of the test
     * @param result whether the test passed
     */
    public static void check(String name, boolean result) {

        if (result) {
            System.out.println(name + ": PASSED");
        } else {
            System.out.println(name + ": FAILED");
        }
    }
}
