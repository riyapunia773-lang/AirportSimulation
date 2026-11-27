
import java.util.Random;

/**
 * Generates passengers using configurable arrival distributions.
 */
public class PassengerGenerator {

    /**
     * Generates passengers and schedules their arrival events.
     *
     * @param engine simulation engine
     * @param config simulation parameters
     */
    public void generatePassengers(
            SimulationEngine engine,
            SimulationConfig config) {

        config.validate();

        Random random = new Random();

        TimeDistribution distribution = new TimeDistribution();

        double arrivalTime = 0;

        for (int i = 1; i <= config.numberOfPassengers; i++) {

            int arrivalGap;

            if (config.arrivalDistribution.equals("CONSTANT")) {

                arrivalGap = distribution.constant(
                        config.constantArrivalTime);

            } else if (config.arrivalDistribution.equals("EXPONENTIAL")) {

                arrivalGap = distribution.exponential(
                        config.meanArrivalTime);

            } else {

                arrivalGap = distribution.uniform(
                        config.minArrivalTime,
                        config.maxArrivalTime);
            }

            arrivalTime += arrivalGap;

            boolean hasBaggage =
                    random.nextDouble() < config.baggageProbability;

            Passenger passenger = new Passenger(
                    i,
                    arrivalTime,
                    hasBaggage
            );

            engine.addEvent(new Event(
                    arrivalTime,
                    "ARRIVAL",
                    passenger,
                    -1
            ));
        }
    }
}
