
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
/**
 * Represents a service point and its passenger queue.
 */
public class ServicePoint {

    String name;
    int passengersServed;
    double availableTime;
    double totalWaitingTime;

    Queue<Passenger> queue;
    Random random = new Random();
    /**
     * Creates a service point.
     *
     * @param name service point name
     */
    public ServicePoint(String name) {
        this.name = name;
        passengersServed = 0;
        availableTime = 0;
        totalWaitingTime = 0;
        queue = new LinkedList<>();
    }
    /**
     * Adds a passenger to the waiting queue.
     *
     * @param passenger arriving passenger
     */
    public void addPassenger(Passenger passenger) {
        queue.add(passenger);
        System.out.println("Passenger " + passenger.id
                + " joined " + name + " queue");
    }

    /**
     * Serves the next passenger in the queue.
     */
    public void serveNext() {

        if (!queue.isEmpty()) {

            Passenger passenger = queue.poll();


            int serviceTime = random.nextInt(4) + 2;

            double startTime =
                    Math.max(passenger.arrivalTime, availableTime);

            double waitingTime =
                    startTime - passenger.arrivalTime;

            availableTime = startTime + serviceTime;

            totalWaitingTime += waitingTime;
            passengersServed++;

            System.out.println("Passenger " + passenger.id
                    + " waited " + waitingTime + " minutes");

            System.out.println("Service time: "
                    + serviceTime + " minutes");
        }
    }
    /**
     * Adds a passenger and serves the next passenger.
     *
     * @param passenger passenger to be added
     */
    public void servePassenger(Passenger passenger) {
        addPassenger(passenger);
        serveNext();
    }

    /**
     * Processes a passenger at the given arrival time.
     *
     * @param passenger passenger to be served
     * @param arrivalTime arrival time at the service point
     * @return service completion time
     */
    public double serveAtTime(Passenger passenger, double arrivalTime) {

        int serviceTime = random.nextInt(4) + 2;

        double startTime = Math.max(arrivalTime, availableTime);
        double waitingTime = startTime - arrivalTime;

        availableTime = startTime + serviceTime;

        totalWaitingTime += waitingTime;
        passengersServed++;

        System.out.println(passenger.id + " at " + name);
        System.out.println("Waiting: " + waitingTime + " minutes");
        System.out.println("Service: " + serviceTime + " minutes");

        return availableTime;
    }
    /**
     * Displays passenger count and average waiting time.
     */
    public void showTotal() {
        System.out.println(name + " served: " + passengersServed);

        if (passengersServed > 0) {
            System.out.println("Average waiting time: "
                    + totalWaitingTime / passengersServed);
        }
    }
}
