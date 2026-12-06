
/**
 * Calculates and provides statistical results for the airport simulation,
 * including average waiting time, average service time and throughput.
 */
public class Statistics {

    private final SimulationEngine engine;

    public Statistics(SimulationEngine engine) {
        this.engine = engine;
    }

    // Average waiting time
    public double getAverageWaitingTime() {
        double totalWaitingTime = 0;
        int completedPassengers = engine.getCompletedPassengers();

        if (completedPassengers == 0) {
            return 0;
        }

        for (Passenger passenger : engine.getCompletedPassengerList()) {
            totalWaitingTime += passenger.getTotalWaitingTime();
        }

        return totalWaitingTime / completedPassengers;
    }

    // Average service time
    public double getAverageServiceTime() {
        double totalServiceTime = 0;
        int completedPassengers = engine.getCompletedPassengers();

        if (completedPassengers == 0) {
            return 0;
        }

        for (Passenger passenger : engine.getCompletedPassengerList()) {
            totalServiceTime += passenger.getTotalServiceTime();
        }

        return totalServiceTime / completedPassengers;
    }

    // Completed passengers per hour
    public double getThroughput() {
        double simulationTime = engine.getCurrentTime();

        if (simulationTime == 0) {
            return 0;
        }

        return (engine.getCompletedPassengers() / simulationTime) * 60;
    }

    // Utilization percentage of a service point
    public double getUtilization(int point, SimulationMetrics metrics) {
        double simulationTime = engine.getCurrentTime();

        if (simulationTime == 0) {
            return 0;
        }

        double busyTime = metrics.getBusyTime(point);

        return (busyTime / simulationTime) * 100;
    }
}