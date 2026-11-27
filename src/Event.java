/**
 * Represents a scheduled event in the simulation.
 */
public class Event {

    double time;
    String type;
    Passenger passenger;
    int point;
    /**
     * Creates a new simulation event.
     *
     * @param time scheduled event time
     * @param type type of event
     * @param passenger passenger involved in the event
     * @param point service point index
     */
    public Event(double time, String type,
                 Passenger passenger, int point) {
        this.time = time;
        this.type = type;
        this.passenger = passenger;
        this.point = point;
    }
}
