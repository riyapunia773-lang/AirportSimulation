
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Connects the JavaFX interface to the simulation backend.
 */
public class SimulationController {

    private SimulationEngine engine;
    private SimulationMetrics metrics;
    private Timeline timeline;

    private double speed = 1.0;
    private boolean running = false;

    private Runnable onUpdate = () -> {};

    public void setOnUpdate(Runnable onUpdate) {
        this.onUpdate = onUpdate;
    }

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

    public void stopSimulation() {

        if (timeline != null) {
            timeline.stop();
        }

        running = false;
        onUpdate.run();
    }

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

    public double getSpeed() {
        return speed;
    }

    public boolean isRunning() {
        return running;
    }

    public SimulationEngine getEngine() {
        return engine;
    }

    public SimulationMetrics getMetrics() {
        return metrics;
    }

    public double getCurrentTime() {
        return engine == null ? 0 : engine.getCurrentTime();
    }

    public int getCompletedPassengers() {
        return engine == null ? 0 : engine.getCompletedPassengers();
    }

    public int getQueueLength(int point) {
        return engine == null ? 0 : engine.getQueueLength(point);
    }

    public boolean isServiceBusy(int point) {
        return engine != null && engine.isServiceBusy(point);
    }

    public int getPassengersServed(int point) {
        return engine == null ? 0 : engine.getPassengersServed(point);
    }

    public boolean isFinished() {
        return engine != null && engine.isFinished();
    }
}
