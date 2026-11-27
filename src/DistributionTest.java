
/**
 * Tests configurable probability distributions.
 */
public class DistributionTest {

    /**
     * Runs distribution tests.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        TimeDistribution distribution = new TimeDistribution();

        boolean uniformCorrect = true;
        boolean exponentialCorrect = true;

        for (int i = 0; i < 1000; i++) {

            int uniformTime = distribution.uniform(2, 8);

            if (uniformTime < 2 || uniformTime > 8) {
                uniformCorrect = false;
            }

            int exponentialTime = distribution.exponential(5.0);

            if (exponentialTime <= 0) {
                exponentialCorrect = false;
            }
        }

        check("Uniform distribution", uniformCorrect);

        check("Constant distribution",
                distribution.constant(5) == 5);

        check("Exponential distribution", exponentialCorrect);

        String[] types = {
                "UNIFORM",
                "CONSTANT",
                "EXPONENTIAL"
        };

        for (String type : types) {

            SimulationConfig config = new SimulationConfig();

            config.numberOfPassengers = 10;
            config.arrivalDistribution = type;

            for (int i = 0; i < 4; i++) {
                config.serviceDistribution[i] = type;
            }

            SimulationEngine engine =
                    new SimulationEngine(config);

            PassengerGenerator generator =
                    new PassengerGenerator();

            generator.generatePassengers(engine, config);

            engine.run();

            check(type + " simulation test",
                    engine.getCompletedPassengers() == 10
                            && engine.isFinished());

            if (type.equals("CONSTANT")) {

                boolean correct = true;

                for (int i = 0; i < 4; i++) {

                    double expected =
                            engine.getPassengersServed(i)
                                    * config.constantServiceTime[i];

                    if (engine.getTotalServiceTime(i)
                            != expected) {

                        correct = false;
                    }
                }

                check("Constant service time test", correct);
            }
        }

        SimulationConfig invalidConfig = new SimulationConfig();

        invalidConfig.arrivalDistribution = "INVALID";

        boolean validationCorrect = false;

        try {
            invalidConfig.validate();
        } catch (IllegalArgumentException e) {
            validationCorrect = true;
        }

        check("Invalid distribution validation",
                validationCorrect);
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
