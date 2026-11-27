
import java.util.LinkedList;
import java.util.Queue;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the airport simulation using the three-phase method.
 */
public class SimulationEngine {

    SimulationClock clock = new SimulationClock();
    EventList eventList = new EventList();

    SimulationConfig config;

    TimeDistribution distribution = new TimeDistribution();

    String[] names = {
            "Self Check-in Kiosk",
            "Check-in Counter",
            "Baggage Drop",
            "Security Check"
    };

    Queue<Passenger>[] queues = new LinkedList[4];

    boolean[] busy = new boolean[4];
    int[] served = new int[4];

    Passenger[] currentPassengers = new Passenger[4];

    double[] totalWaitingTime = new double[4];
    double[] totalServiceTime = new double[4];

    List<Passenger> completedPassengers = new ArrayList<>();

    /**
     * Creates the simulation engine.
     *
     * @param config simulation parameters
     */
    public SimulationEngine(SimulationConfig config) {

        config.validate();

        this.config = config;

        for (int i = 0; i < 4; i++) {
            queues[i] = new LinkedList<>();
        }
    }

    /**
     * Schedules a simulation event.
     *
     * @param event event to be added
     */
    public void addEvent(Event event) {
        eventList.addEvent(event);
    }

    /**
     * Adds a passenger to a service point queue.
     *
     * @param passenger arriving passenger
     * @param point service point index
     */
    private void joinQueue(Passenger passenger, int point) {

        passenger.queueArrivalTime = clock.getTime();

        queues[point].add(passenger);
    }

    /**
     * Generates service time using the selected distribution.
     *
     * @param point service point index
     * @return service time in minutes
     */
    private int generateServiceTime(int point) {

        if (config.serviceDistribution[point].equals("CONSTANT")) {

            return distribution.constant(
                    config.constantServiceTime[point]);

        } else if (config.serviceDistribution[point]
                .equals("EXPONENTIAL")) {

            return distribution.exponential(
                    config.meanServiceTime[point]);

        } else {

            return distribution.uniform(
                    config.minServiceTime[point],
                    config.maxServiceTime[point]);
        }
    }

    /**
     * Executes one three-phase simulation step.
     */
    public void step() {

        if (eventList.isEmpty()) {
            return;
        }

        // PHASE A
        double nextTime = eventList.getNextEventTime();
        clock.setTime(nextTime);

        System.out.println("Time: " + clock.getTime());

        // PHASE B
        while (!eventList.isEmpty()
                && eventList.getNextEventTime() == clock.getTime()) {

            Event event = eventList.getNextEvent();

            if (event.type.equals("ARRIVAL")) {

                int point = event.passenger.id % 2;

                joinQueue(event.passenger, point);

                System.out.println("Passenger "
                        + event.passenger.id
                        + " arrived at " + names[point]);
            }

            if (event.type.equals("FINISHED")) {

                int point = event.point;

                busy[point] = false;

                currentPassengers[point] = null;

                served[point]++;

                System.out.println("Passenger "
                        + event.passenger.id
                        + " finished " + names[point]);

                if (point == 0 || point == 1) {

                    if (event.passenger.hasBaggage) {
                        joinQueue(event.passenger, 2);
                    } else {
                        joinQueue(event.passenger, 3);
                    }

                } else if (point == 2) {

                    joinQueue(event.passenger, 3);

                } else {

                    event.passenger.completionTime =
                            clock.getTime();

                    completedPassengers.add(event.passenger);

                    System.out.println("Passenger "
                            + event.passenger.id
                            + " exited airport");
                }
            }
        }

        // PHASE C
        boolean serviceStarted;

        do {

            serviceStarted = false;

            for (int i = 0; i < 4; i++) {

                if (!busy[i] && !queues[i].isEmpty()) {

                    Passenger passenger = queues[i].poll();

                    busy[i] = true;

                    currentPassengers[i] = passenger;

                    double waitingTime = clock.getTime()
                            - passenger.queueArrivalTime;

                    passenger.totalWaitingTime += waitingTime;

                    totalWaitingTime[i] += waitingTime;

                    int serviceTime = generateServiceTime(i);

                    passenger.totalServiceTime += serviceTime;

                    totalServiceTime[i] += serviceTime;

                    double finishTime =
                            clock.getTime() + serviceTime;

                    eventList.addEvent(new Event(
                            finishTime,
                            "FINISHED",
                            passenger,
                            i
                    ));

                    System.out.println("Started Passenger "
                            + passenger.id
                            + " at " + names[i]);

                    System.out.println("Waiting time: "
                            + waitingTime + " minutes");

                    System.out.println("Service time: "
                            + serviceTime + " minutes");

                    serviceStarted = true;
                }
            }

        } while (serviceStarted);

        System.out.println();
    }

    /**
     * Runs the simulation until all events are processed.
     */
    public void run() {

        while (!isFinished()) {
            step();
        }

        System.out.println("Simulation finished!");

        for (int i = 0; i < 4; i++) {

            System.out.println(names[i]
                    + " served: " + served[i]);
        }
    }

    /**
     * @return current simulation time in minutes
     */
    public double getCurrentTime() {
        return clock.getTime();
    }

    /**
     * @param point service point index
     * @return current queue length
     */
    public int getQueueLength(int point) {
        return queues[point].size();
    }

    /**
     * @param point service point index
     * @return number of passengers served
     */
    public int getPassengersServed(int point) {
        return served[point];
    }

    /**
     * @param point service point index
     * @return true if the service point is busy
     */
    public boolean isServiceBusy(int point) {
        return busy[point];
    }

    /**
     * @param point service point index
     * @return service point name
     */
    public String getServicePointName(int point) {
        return names[point];
    }

    /**
     * @return number of completed passengers
     */
    public int getCompletedPassengers() {
        return served[3];
    }

    /**
     * @return true if no scheduled events remain
     */
    public boolean isFinished() {
        return eventList.isEmpty();
    }

    /**
     * @param point service point index
     * @return total waiting time of passengers
     * who have started service
     */
    public double getTotalWaitingTime(int point) {
        return totalWaitingTime[point];
    }

    /**
     * @param point service point index
     * @return total scheduled service duration
     */
    public double getTotalServiceTime(int point) {
        return totalServiceTime[point];
    }

    /**
     * @return a copy of the completed passenger list
     */
    public List<Passenger> getCompletedPassengerList() {
        return new ArrayList<>(completedPassengers);
    }

    /**
     * Returns IDs of passengers waiting in a queue.
     *
     * @param point service point index
     * @return list of waiting passenger IDs
     */
    public List<Integer> getWaitingPassengerIds(int point) {

        List<Integer> ids = new ArrayList<>();

        for (Passenger passenger : queues[point]) {
            ids.add(passenger.getId());
        }

        return ids;
    }

    /**
     * Returns the ID of the passenger receiving service.
     *
     * @param point service point index
     * @return passenger ID, or -1 if the service point is free
     */
    public int getCurrentPassengerId(int point) {

        if (currentPassengers[point] == null) {
            return -1;
        }

        return currentPassengers[point].getId();
    }
}
