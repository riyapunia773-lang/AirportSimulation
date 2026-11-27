
/**
 * Tests passenger routes with and without baggage.
 */
public class RouteTest {

    /**
     * Runs passenger route tests.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SimulationConfig config = new SimulationConfig();

        config.numberOfPassengers = 10;

        // No passengers have baggage
        config.baggageProbability = 0.0;

        SimulationEngine engine =
                new SimulationEngine(config);

        PassengerGenerator generator =
                new PassengerGenerator();

        generator.generatePassengers(engine, config);

        engine.run();

        System.out.println("\n--- ROUTE TEST RESULTS ---");

        check("Kiosk test",
                engine.getPassengersServed(0) == 5);

        check("Counter test",
                engine.getPassengersServed(1) == 5);

        check("Skip baggage drop test",
                engine.getPassengersServed(2) == 0);

        check("Security check test",
                engine.getPassengersServed(3) == 10);

        check("Completed passengers test",
                engine.getCompletedPassengers() == 10);

        check("Simulation finished test",
                engine.isFinished());
    }

    /**
     * Displays the test result.
     *
     * @param name test name
     * @param result test condition
     */
    public static void check(String name, boolean result) {

        if (result) {
            System.out.println(name + ": PASSED");
        } else {
            System.out.println(name + ": FAILED");
        }
    }
}
