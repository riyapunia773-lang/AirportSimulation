import javafx.animation.TranslateTransition;
import javafx.animation.Interpolator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PassengerAnimation extends VBox {

    private final Pane airport = new Pane();

    private final Map<Integer, StackPane> passengers =
            new HashMap<>();

    private final Map<Integer, TranslateTransition> transitions =
            new HashMap<>();

    private final Set<Integer> departing = new HashSet<>();

    private SimulationEngine previousEngine;

    private final String[] names = {
            "Self Check-in Kiosk",
            "Check-in Counter",
            "Baggage Drop",
            "Security Check"
    };

    private final double[] stationX = {20, 320, 170, 170};
    private final double[] stationY = {90, 90, 260, 430};

    public PassengerAnimation() {

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Live Airport Animation");

        title.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;"
        );

        Label legend = new Label(
                "Blue: Moving | Orange: Waiting | Green: In service"
        );

        legend.setWrapText(true);

        airport.setPrefSize(600, 650);
        airport.setMinSize(600, 650);

        airport.setStyle(
                "-fx-background-color: #eef2f7;" +
                        "-fx-background-radius: 10;"
        );

        addLabel("Passenger Arrival", 240, 15);
        addLabel("Departure", 265, 610);

        for (int i = 0; i < 4; i++) {
            createStation(i);
        }

        getChildren().addAll(title, legend, airport);
    }

    private void addLabel(String text, double x, double y) {

        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");
        label.setLayoutX(x);
        label.setLayoutY(y);

        airport.getChildren().add(label);
    }

    private void createStation(int point) {

        double x = stationX[point];
        double y = stationY[point];

        Rectangle background = new Rectangle(260, 145);

        background.setX(x);
        background.setY(y);
        background.setArcWidth(15);
        background.setArcHeight(15);

        background.setFill(Color.WHITE);
        background.setStroke(Color.LIGHTGRAY);

        airport.getChildren().add(background);

        addLabel(names[point], x + 12, y + 8);
        addLabel("In service", x + 12, y + 35);
        addLabel("Waiting", x + 12, y + 65);
    }

    private StackPane createPassenger(int id) {

        Circle circle = new Circle(11, Color.DODGERBLUE);

        Label number = new Label(String.valueOf(id));

        number.setStyle(
                "-fx-text-fill: white;" +
                        "-fx-font-size: 9px;"
        );

        StackPane passenger = new StackPane(circle, number);

        passenger.setAlignment(Pos.CENTER);
        passenger.setManaged(false);

        passenger.resize(22, 22);

        passenger.setTranslateX(289);
        passenger.setTranslateY(40);

        airport.getChildren().add(passenger);

        return passenger;
    }

    private void setColor(StackPane passenger, Color color) {

        Circle circle = (Circle) passenger.getChildren().get(0);
        circle.setFill(color);
    }

    private void movePassenger(int id,
                               double x,
                               double y,
                               Color color,
                               boolean removeAfter) {

        StackPane passenger = passengers.computeIfAbsent(
                id, this::createPassenger
        );

        TranslateTransition previous = transitions.remove(id);

        if (previous != null) {
            previous.stop();
        }

        setColor(passenger, Color.DODGERBLUE);

        TranslateTransition movement =
                new TranslateTransition(
                        Duration.millis(350), passenger
                );

        movement.setToX(x);
        movement.setToY(y);
        movement.setInterpolator(Interpolator.EASE_BOTH);

        movement.setOnFinished(event -> {

            transitions.remove(id);

            if (removeAfter) {

                airport.getChildren().remove(passenger);
                passengers.remove(id);
                departing.remove(id);

            } else {

                setColor(passenger, color);
            }
        });

        transitions.put(id, movement);

        movement.play();
    }

    private void clearPassengers() {

        for (TranslateTransition transition :
                transitions.values()) {

            transition.stop();
        }

        transitions.clear();

        airport.getChildren().removeAll(passengers.values());

        passengers.clear();
        departing.clear();
    }

    public void update(SimulationEngine engine) {

        if (engine != previousEngine) {

            clearPassengers();
            previousEngine = engine;
        }

        if (engine == null) {
            return;
        }

        Set<Integer> activeIds = new HashSet<>();

        for (int i = 0; i < 4; i++) {

            int position = 0;

            for (int id : engine.getWaitingPassengerIds(i)) {

                activeIds.add(id);

                double x = stationX[i] + 12
                        + (position % 9) * 26;

                double y = stationY[i] + 87
                        + (position / 9) * 24;

                movePassenger(
                        id, x, y, Color.ORANGE, false
                );

                position++;
            }

            int currentId = engine.getCurrentPassengerId(i);

            if (currentId != -1) {

                activeIds.add(currentId);

                movePassenger(
                        currentId,
                        stationX[i] + 120,
                        stationY[i] + 32,
                        Color.FORESTGREEN,
                        false
                );
            }
        }

        for (int id : new HashSet<>(passengers.keySet())) {

            if (!activeIds.contains(id)
                    && !departing.contains(id)) {

                departing.add(id);

                movePassenger(
                        id,
                        289,
                        625,
                        Color.FORESTGREEN,
                        true
                );
            }
        }
    }
}