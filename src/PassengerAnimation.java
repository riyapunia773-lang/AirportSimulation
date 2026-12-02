import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class PassengerAnimation extends VBox {

    private final FlowPane[] queues = new FlowPane[4];
    private final StackPane[] serviceAreas = new StackPane[4];

    private final String[] names = {
            "Self Check-in Kiosk",
            "Check-in Counter",
            "Baggage Drop",
            "Security Check"
    };

    public PassengerAnimation() {

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Passenger Movement");
        title.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;"
        );

        Label legend = new Label(
                "Orange: Waiting | Green: In service"
        );

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        for (int i = 0; i < 4; i++) {

            Label name = new Label(names[i]);
            name.setStyle("-fx-font-weight: bold;");

            queues[i] = new FlowPane(5, 5);
            queues[i].setPrefWrapLength(220);

            serviceAreas[i] = new StackPane();
            serviceAreas[i].setMinHeight(35);

            VBox card = new VBox(8,
                    name,
                    new Label("In service"),
                    serviceAreas[i],
                    new Label("Waiting"),
                    queues[i]
            );

            card.setPadding(new Insets(12));
            card.setPrefWidth(280);

            card.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 10;"
            );

            grid.add(card, i % 2, i / 2);
        }

        getChildren().addAll(title, legend, grid);

        update(null);
    }

    private StackPane createPassenger(int id, Color color) {

        Circle circle = new Circle(13, color);

        Label number = new Label(String.valueOf(id));
        number.setStyle("-fx-text-fill: white;");

        StackPane passenger = new StackPane(circle, number);
        passenger.setAlignment(Pos.CENTER);

        return passenger;
    }

    public void update(SimulationEngine engine) {

        for (int i = 0; i < 4; i++) {

            queues[i].getChildren().clear();
            serviceAreas[i].getChildren().clear();

            if (engine == null) {
                continue;
            }

            for (int id : engine.getWaitingPassengerIds(i)) {

                queues[i].getChildren().add(
                        createPassenger(id, Color.ORANGE)
                );
            }

            int currentId = engine.getCurrentPassengerId(i);

            if (currentId != -1) {

                serviceAreas[i].getChildren().add(
                        createPassenger(currentId, Color.FORESTGREEN)
                );
            }
        }
    }
}