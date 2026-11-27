
/**
 * Represents a passenger in the airport simulation.
 */
public class Passenger {

    int id;
    double arrivalTime;
    boolean hasBaggage;

    double queueArrivalTime;
    double totalWaitingTime;
    double totalServiceTime;
    double completionTime;

    /**
     * Creates a new passenger.
     *
     * @param id unique passenger ID
     * @param arrivalTime passenger arrival time
     * @param hasBaggage whether the passenger has baggage
     */
    public Passenger(int id, double arrivalTime,
                     boolean hasBaggage) {

        this.id = id;
        this.arrivalTime = arrivalTime;
        this.hasBaggage = hasBaggage;

        queueArrivalTime = arrivalTime;
        totalWaitingTime = 0;
        totalServiceTime = 0;
        completionTime = 0;
    }

    /**
     * Returns the passenger ID.
     *
     * @return passenger ID
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the total waiting time.
     *
     * @return waiting time in minutes
     */
    public double getTotalWaitingTime() {
        return totalWaitingTime;
    }

    /**
     * Returns the total service time.
     *
     * @return service time in minutes
     */
    public double getTotalServiceTime() {
        return totalServiceTime;
    }

    /**
     * Returns the passenger completion time.
     *
     * @return completion time in minutes
     */
    public double getCompletionTime() {
        return completionTime;
    }

    /**
     * Displays passenger information.
     */
    public void showInfo() {

        System.out.println("Passenger ID: " + id);
        System.out.println("Arrival Time: " + arrivalTime);
        System.out.println("Has Baggage: " + hasBaggage);
    }
}
