
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Connects the JavaFX interface to the simulation backend.
 * Manages simulation execution, speed control, state,
 * and updates to the graphical user interface.
 *
 * @author Khushbu
 */
public class SimulationController {

    /**
     * The engine responsible for executing the simulation.
     */
    private SimulationEngine engine;

    /**
     * Collects simulation performance measurements.
     */
    private SimulationMetrics metrics;

    /**
     * JavaFX timeline that schedules simulation steps.
     */
    private Timeline timeline;

    /**
     * Current simulation playback speed multiplier.
     */
    private double speed = 1.0;

    /**
     * Indicates whether the simulation is currently running.
     */
    private boolean running = false;

    /**
     * Callback used to notify the graphical interface
     * when the simulation state changes.
     */
    private Runnable onUpdate = () -> {};

    /**
     * Registers the callback for updating the user interface.
     *
     * @param onUpdate callback executed when the state changes
     */
    public void setOnUpdate(Runnable onUpdate) {
        this.onUpdate = onUpdate;
    }

    /**
     * Starts a new simulation using the provided configuration.
     * Initializes the engine, metrics, passenger generator,
     * and JavaFX timeline.
     *
     * @param config simulation configuration parameters
     * @throws IllegalArgumentException if the configuration is invalid
     */
    public void startSimulation(SimulationConfig config) {

        if (running) {
            return;
        }

        config.validate();

        engine = new SimulationEngine(config);
        metrics = new SimulationMetrics();

        PassengerGenerator generator = new PassengerGenerator();
        generator.generatePassengers(engine, config);

        timeline = new Timeline(
                new KeyFrame(
                        Duration.millis(500),
                        event -> executeStep()
                )
        );

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.setRate(speed);

        running = true;
        timeline.play();

        onUpdate.run();
    }

    /**
     * Executes one simulation step and updates the metrics.
     * Stops the simulation when no scheduled events remain.
     */
    private void executeStep() {

        if (engine == null || engine.isFinished()) {
            stopSimulation();
            return;
        }

        metrics.step(engine);

        if (engine.isFinished()) {
            stopSimulation();
        } else {
            onUpdate.run();
        }
    }

    /**
     * Stops simulation execution and updates the user interface.
     * Preserves the current simulation state.
     */
    public void stopSimulation() {

        if (timeline != null) {
            timeline.stop();
        }

        running = false;
        onUpdate.run();
    }

    /**
     * Stops the timeline and clears the simulation engine
     * and performance metrics.
     * Restores the controller to its initial execution state
     * while retaining the selected speed.
     */
    public void resetSimulation() {

        if (timeline != null) {
            timeline.stop();
        }

        timeline = null;
        engine = null;
        metrics = null;
        running = false;

        onUpdate.run();
    }

    /**
     * Changes the simulation playback speed.
     * The speed can be adjusted during execution.
     *
     * @param speed positive playback speed multiplier
     * @throws IllegalArgumentException if speed is not finite
     *                                  or is less than or equal to zero
     */
    public void setSpeed(double speed) {

        if (!Double.isFinite(speed) || speed <= 0) {
            throw new IllegalArgumentException(
                    "Speed must be positive."
            );
        }

        this.speed = speed;

        if (timeline != null) {
            timeline.setRate(speed);
        }
    }

    /**
     * Returns the current simulation playback speed.
     *
     * @return playback speed multiplier
     */
    public double getSpeed() {
        return speed;
    }

    /**
     * Checks whether the simulation is running.
     *
     * @return true if the simulation is running
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * Returns the current simulation engine.
     *
     * @return simulation engine, or null if not initialized
     */
    public SimulationEngine getEngine() {
        return engine;
    }

    /**
     * Returns the simulation performance metrics.
     *
     * @return simulation metrics, or null if not initialized
     */
    public SimulationMetrics getMetrics() {
        return metrics;
    }

    /**
     * Returns the current simulated time.
     *
     * @return simulation time in minutes, or zero if not initialized
     */
    public double getCurrentTime() {
        return engine == null ? 0 : engine.getCurrentTime();
    }

    /**
     * Returns the number of passengers who have completed
     * the airport simulation.
     *
     * @return completed passenger count
     */
    public int getCompletedPassengers() {
        return engine == null ? 0 : engine.getCompletedPassengers();
    }

    /**
     * Returns the number of passengers waiting at a service point.
     *
     * @param point service point index from 0 to 3
     * @return current queue length
     */
    public int getQueueLength(int point) {
        return engine == null ? 0 : engine.getQueueLength(point);
    }

    /**
     * Checks whether a service point is currently busy.
     *
     * @param point service point index from 0 to 3
     * @return true if the service point is busy
     */
    public boolean isServiceBusy(int point) {
        return engine != null && engine.isServiceBusy(point);
    }

    /**
     * Returns the number of passengers served at a service point.
     *
     * @param point service point index from 0 to 3
     * @return number of passengers served
     */
    public int getPassengersServed(int point) {
        return engine == null ? 0 : engine.getPassengersServed(point);
    }

    /**
     * Checks whether the simulation has processed all events.
     *
     * @return true if an initialized simulation has finished
     */
    public boolean isFinished() {
        return engine != null && engine.isFinished();
    }
}
