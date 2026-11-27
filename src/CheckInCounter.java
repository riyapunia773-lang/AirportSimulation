/**
 * Represents a basic airport check-in counter.
 */
public class CheckInCounter {

    int counterNumber;
    int passengersServed;
    /**
     * Creates a check-in counter.
     *
     * @param counterNumber counter identification number
     */
    public CheckInCounter(int counterNumber) {
        this.counterNumber = counterNumber;
        passengersServed = 0;
    }

    /**
     * Checks in a passenger.
     *
     * @param passenger passenger to check in
     */
    public void checkIn(Passenger passenger) {
        System.out.println("Counter " + counterNumber
                + " checking in Passenger " + passenger.id);

        passengersServed++;
    }
    /**
     * Displays the total number of passengers served.
     */
    public void showTotal() {
        System.out.println("Total passengers served: "
                + passengersServed);
    }
}
