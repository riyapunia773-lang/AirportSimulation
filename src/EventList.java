
import java.util.PriorityQueue;
import java.util.Comparator;
/**
 * Stores simulation events in chronological order.
 */
public class EventList {

    PriorityQueue<Event> events;
    /**
     * Creates an empty event list ordered by event time.
     */
    public EventList() {

        events = new PriorityQueue<>(
                Comparator.comparingDouble(e -> e.time)
        );
    }
    /**
     * Adds an event to the event list.
     *
     * @param event event to be added
     */
    public void addEvent(Event event) {
        events.add(event);
    }

    /**
     * Removes and returns the next scheduled event.
     *
     * @return next event, or null if the list is empty
     */
    public Event getNextEvent() {
        return events.poll();
    }
    /**
     * Checks whether the event list is empty.
     *
     * @return true if no events remain
     */
    public boolean isEmpty() {
        return events.isEmpty();
    }

    /**
     * Returns the time of the next scheduled event.
     * The event list must not be empty.
     *
     * @return next event time
     */
    public double getNextEventTime() {
        return events.peek().time;
    }
}
