
import java.util.Random;

/**
 * Generates simulation times using different distributions.
 */
public class TimeDistribution {

    private Random random = new Random();

    /**
     * Generates a uniformly distributed time.
     *
     * @param min minimum time
     * @param max maximum time
     * @return random time
     */
    public int uniform(int min, int max) {

        return random.nextInt(max - min + 1) + min;
    }

    /**
     * Returns a fixed time.
     *
     * @param value fixed time
     * @return constant time
     */
    public int constant(int value) {

        return value;
    }

    /**
     * Generates a positive time using an exponential distribution.
     *
     * @param mean distribution mean
     * @return random time rounded up to whole minutes
     */
    public int exponential(double mean) {

        if (!Double.isFinite(mean) || mean <= 0) {
            throw new IllegalArgumentException(
                    "Mean must be positive.");
        }

        double value =
                -mean * Math.log(1 - random.nextDouble());

        return Math.max(1, (int) Math.ceil(value));
    }
}

