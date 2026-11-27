
/**
 * Tests the statistics data recorded by the simulation.
 */
public class StatisticsTest {

    /**
     * Runs statistics tests.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SimulationConfig config = new SimulationConfig();

        config.numberOfPassengers = 10;

        SimulationEngine engine = new SimulationEngine(config);

        PassengerGenerator generator = new PassengerGenerator();

        generator.generatePassengers(engine, config);

        engine.run();

        System.out.println("\n--- STATISTICS TESTS ---");

        check("Completed passenger list",
                engine.getCompletedPassengerList().size() == 10);

        for (int i = 0; i < 4; i++) {

            check("Waiting time test " + i,
                    engine.getTotalWaitingTime(i) >= 0);

            check("Service time test " + i,
                    engine.getTotalServiceTime(i) >= 0);
        }

        for (Passenger passenger :
                engine.getCompletedPassengerList()) {

            double expectedTime =
                    passenger.getTotalWaitingTime()
                            + passenger.getTotalServiceTime();

            double actualTime =
                    passenger.getCompletionTime()
                            - passenger.arrivalTime;

            check("Passenger " + passenger.getId()
                            + " time calculation",
                    Math.abs(expectedTime - actualTime) < 0.0001);
        }
    }

    /**
     * Displays the result of a test.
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
