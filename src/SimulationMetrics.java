
/**
 * Tracks elapsed busy time during the simulation.
 */
public class SimulationMetrics {

    private double[] busyTime = new double[4];

    /**
     * Executes one simulation step and records busy time.
     *
     * @param engine simulation engine
     */
    public void step(SimulationEngine engine) {

        double previousTime = engine.getCurrentTime();

        boolean[] wasBusy = new boolean[4];

        for (int i = 0; i < 4; i++) {
            wasBusy[i] = engine.isServiceBusy(i);
        }

        engine.step();

        double elapsedTime =
                engine.getCurrentTime() - previousTime;

        for (int i = 0; i < 4; i++) {

            if (wasBusy[i]) {
                busyTime[i] += elapsedTime;
            }
        }
    }

    /**
     * Returns the elapsed busy time.
     *
     * @param point service point index
     * @return busy time in minutes
     */
    public double getBusyTime(int point) {
        return busyTime[point];
    }
}
