
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationConfigTest {

    @Test
    void validConfigurationShouldPass() {
        SimulationConfig config = new SimulationConfig();

        assertDoesNotThrow(config::validate);
    }

    @Test
    void zeroPassengersShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.numberOfPassengers = 0;

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }

    @Test
    void invalidBaggageProbabilityShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.baggageProbability = 1.5;

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }

    @Test
    void invalidArrivalDistributionShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.arrivalDistribution = "INVALID";

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }

    @Test
    void invalidServiceDistributionShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.serviceDistribution[0] = "INVALID";

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }

    @Test
    void invalidUniformServiceTimeShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.minServiceTime[0] = 5;
        config.maxServiceTime[0] = 2;

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }

    @Test
    void invalidConstantServiceTimeShouldBeRejected() {
        SimulationConfig config = new SimulationConfig();
        config.serviceDistribution[0] = "CONSTANT";
        config.constantServiceTime[0] = 0;

        assertThrows(IllegalArgumentException.class,
                config::validate);
    }
}
