
/**
 * Stores and validates configurable simulation parameters.
 */
public class SimulationConfig {

    public int numberOfPassengers = 20;

    public int minArrivalTime = 1;
    public int maxArrivalTime = 3;

    public double baggageProbability = 0.5;

    public int[] minServiceTime = {1, 3, 2, 4};
    public int[] maxServiceTime = {3, 6, 4, 8};

    // Arrival distribution settings
    public String arrivalDistribution = "UNIFORM";

    public int constantArrivalTime = 2;
    public double meanArrivalTime = 2.0;

    // Service distribution settings
    public String[] serviceDistribution = {
            "UNIFORM",
            "UNIFORM",
            "UNIFORM",
            "UNIFORM"
    };

    public int[] constantServiceTime = {2, 4, 3, 6};

    public double[] meanServiceTime = {
            2.0, 4.5, 3.0, 6.0
    };

    /**
     * Validates all simulation parameters.
     *
     * @throws IllegalArgumentException if parameters are invalid
     */
    public void validate() {

        if (numberOfPassengers <= 0) {
            throw new IllegalArgumentException(
                    "Passenger count must be positive.");
        }

        if (!(baggageProbability >= 0
                && baggageProbability <= 1)) {

            throw new IllegalArgumentException(
                    "Invalid baggage probability.");
        }

        validateDistribution(
                arrivalDistribution,
                minArrivalTime,
                maxArrivalTime,
                constantArrivalTime,
                meanArrivalTime
        );

        if (minServiceTime == null
                || maxServiceTime == null
                || serviceDistribution == null
                || constantServiceTime == null
                || meanServiceTime == null
                || minServiceTime.length != 4
                || maxServiceTime.length != 4
                || serviceDistribution.length != 4
                || constantServiceTime.length != 4
                || meanServiceTime.length != 4) {

            throw new IllegalArgumentException(
                    "Four service points are required.");
        }

        for (int i = 0; i < 4; i++) {

            validateDistribution(
                    serviceDistribution[i],
                    minServiceTime[i],
                    maxServiceTime[i],
                    constantServiceTime[i],
                    meanServiceTime[i]
            );
        }
    }

    /**
     * Validates the parameters of a selected distribution.
     *
     * @param type distribution type
     * @param min minimum time
     * @param max maximum time
     * @param constant fixed time
     * @param mean exponential mean
     */
    private void validateDistribution(
            String type, int min, int max,
            int constant, double mean) {

        if ("UNIFORM".equals(type)) {

            if (min <= 0 || max < min) {
                throw new IllegalArgumentException(
                        "Invalid uniform distribution.");
            }

        } else if ("CONSTANT".equals(type)) {

            if (constant <= 0) {
                throw new IllegalArgumentException(
                        "Constant time must be positive.");
            }

        } else if ("EXPONENTIAL".equals(type)) {

            if (!Double.isFinite(mean) || mean <= 0) {
                throw new IllegalArgumentException(
                        "Mean must be positive.");
            }

        } else {

            throw new IllegalArgumentException(
                    "Invalid distribution type.");
        }
    }
}
