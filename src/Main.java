
/**
 * Starts the airport simulation and displays final results.
 */
public class Main {

    /**
     * Runs the airport simulation.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SimulationConfig config = new SimulationConfig();

        SimulationEngine engine = new SimulationEngine(config);

        PassengerGenerator generator = new PassengerGenerator();

        SimulationMetrics metrics = new SimulationMetrics();

        generator.generatePassengers(engine, config);

        while (!engine.isFinished()) {
            metrics.step(engine);
        }

        System.out.println("\n--- Final Results ---");

        System.out.println("Simulation time: "
                + engine.getCurrentTime());

        System.out.println("Completed passengers: "
                + engine.getCompletedPassengers());

        for (int i = 0; i < 4; i++) {

            System.out.println(engine.getServicePointName(i)
                    + " busy time: "
                    + metrics.getBusyTime(i)
                    + " minutes");
        }
    }
}
