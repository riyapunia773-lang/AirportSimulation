/**
 * Maintains the current simulation time.
 */
public class SimulationClock {

    double currentTime;

    /**
     * Creates a clock starting at zero.
     */
    public SimulationClock() {
        currentTime = 0;
    }
    /**
     * Updates the simulation time.
     *
     * @param time new simulation time
     */
    public void setTime(double time) {
        currentTime = time;
    }
    /**
     * Returns the current simulation time.
     *
     * @return current time in minutes
     */
    public double getTime() {
        return currentTime;
    }
}

