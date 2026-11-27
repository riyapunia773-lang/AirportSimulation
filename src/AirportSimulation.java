/**
 * Represents the initial airport passenger routing model.
 */
public class AirportSimulation {

    ServicePoint kiosk = new ServicePoint("Self Check-in Kiosk");
    ServicePoint counter = new ServicePoint("Check-in Counter");
    ServicePoint baggage = new ServicePoint("Baggage Drop");
    ServicePoint security = new ServicePoint("Security Check");
    /**
     * Processes a passenger through airport service points.
     *
     * @param passenger passenger to be processed
     */
    public void processPassenger(Passenger passenger) {

        double time = passenger.arrivalTime;

        System.out.println("\nPassenger " + passenger.id + " arrived");

        // Choose check-in route
        if (passenger.id % 2 == 0) {
            time = counter.serveAtTime(passenger, time);
        } else {
            time = kiosk.serveAtTime(passenger, time);
        }

        // Baggage route
        if (passenger.hasBaggage) {
            time = baggage.serveAtTime(passenger, time);
        }

        // All passengers go through security
        time = security.serveAtTime(passenger, time);

        System.out.println("Passenger " + passenger.id
                + " finished at " + time + " minutes");
    }
    /**
     * Displays the results of all service points.
     */
    public void showResults() {
        kiosk.showTotal();
        counter.showTotal();
        baggage.showTotal();
        security.showTotal();
    }
}
