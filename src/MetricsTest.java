
/**
 * Tests busy time tracking and passenger animation data.
 */
public class MetricsTest {

    /**
     * Runs metrics and animation tests.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SimulationConfig config = new SimulationConfig();

        config.numberOfPassengers = 10;

        SimulationEngine engine = new SimulationEngine(config);

        PassengerGenerator generator = new PassengerGenerator();

        SimulationMetrics metrics = new SimulationMetrics();

        generator.generatePassengers(engine, config);

        boolean animationCorrect = true;

        while (!engine.isFinished()) {

            metrics.step(engine);

            for (int i = 0; i < 4; i++) {

                if (engine.getWaitingPassengerIds(i).size()
                        != engine.getQueueLength(i)) {

                    animationCorrect = false;
                }

                if (engine.isServiceBusy(i)
                        != (engine.getCurrentPassengerId(i) != -1)) {

                    animationCorrect = false;
                }
            }
        }

        System.out.println("\n--- METRICS TESTS ---");

        for (int i = 0; i < 4; i++) {

            check("Busy time test " + i,
                    metrics.getBusyTime(i) >= 0
                            && metrics.getBusyTime(i)
                            <= engine.getCurrentTime());

            check("Service duration test " + i,
                    Math.abs(metrics.getBusyTime(i)
                            - engine.getTotalServiceTime(i)) < 0.0001);

            check("Empty animation queue test " + i,
                    engine.getWaitingPassengerIds(i).isEmpty());

            check("Current passenger test " + i,
                    engine.getCurrentPassengerId(i) == -1);
        }

        check("Live animation data test", animationCorrect);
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
