import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

/**
 * JavaFX graphical user interface for the airport simulation.
 */
public class SimulationView extends Application {

    private final SimulationController controller =
            new SimulationController();

    private boolean resultsSaved = false;

    private final String[] serviceNames = {
            "Self Check-in Kiosk",
            "Check-in Counter",
            "Baggage Drop",
            "Security Check"
    };

    private final TextField passengerCount =
            new TextField("20");

    private final TextField baggageProbability =
            new TextField("0.5");

    private final DistributionInput[] distributions =
            new DistributionInput[5];

    private final Label[] queueLabels = new Label[4];
    private final Label[] serviceLabels = new Label[4];
    private final Label[] servedLabels = new Label[4];

    private final Label timeLabel = new Label("0.0 min");
    private final Label completedLabel = new Label("0");
    private final Label statusLabel = new Label("Ready");

    private final Button startButton = new Button("Start");
    private final Button stopButton = new Button("Stop");
    private final Button resetButton = new Button("Reset");

    private final Slider speedSlider =
            new Slider(0.5, 5, 1);

    private VBox configurationPanel;
    private StatisticsView statisticsView;
    private PassengerAnimation passengerAnimation;

    @Override
    public void start(Stage stage) {

        BorderPane root = new BorderPane();

        root.setStyle(
                "-fx-background-color: #eef2f7;"
        );

        // HEADER

        Label title =
                new Label("Airport Check-in Simulator");

        title.setStyle(
                "-fx-font-size: 23px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitle =
                new Label("Three-phase airport simulation");

        subtitle.setStyle(
                "-fx-text-fill: #cbd5e1;" +
                        "-fx-font-size: 12px;"
        );

        VBox header = new VBox(3, title, subtitle);

        header.setPadding(new Insets(10, 15, 10, 15));

        header.setStyle(
                "-fx-background-color: #17324d;"
        );

        root.setTop(header);

        // CONFIGURATION PANEL

        configurationPanel = createConfigurationPanel();

        ScrollPane configurationScroll =
                new ScrollPane(configurationPanel);

        configurationScroll.setFitToWidth(true);
        configurationScroll.setPrefWidth(300);
        configurationScroll.setMinHeight(0);

        configurationScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        root.setLeft(configurationScroll);

        // LIVE DASHBOARD

        VBox dashboard = new VBox(10);

        dashboard.setPadding(new Insets(12));

        Label dashboardTitle =
                new Label("Live Simulation");

        dashboardTitle.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;"
        );

        HBox summary = new HBox(10,
                createSummaryCard(
                        "Simulation Time", timeLabel
                ),
                createSummaryCard(
                        "Completed Passengers", completedLabel
                )
        );

        GridPane serviceGrid = new GridPane();

        serviceGrid.setHgap(10);
        serviceGrid.setVgap(10);

        for (int i = 0; i < 4; i++) {

            VBox card = createServiceCard(i);

            serviceGrid.add(card, i % 2, i / 2);

            GridPane.setHgrow(card, Priority.ALWAYS);
        }

        ColumnConstraints column1 =
                new ColumnConstraints();

        column1.setPercentWidth(50);

        ColumnConstraints column2 =
                new ColumnConstraints();

        column2.setPercentWidth(50);

        serviceGrid.getColumnConstraints().addAll(
                column1, column2
        );

        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #17324d;"
        );

        dashboard.getChildren().addAll(
                dashboardTitle,
                summary,
                serviceGrid,
                statusLabel
        );

        statisticsView = new StatisticsView();
        dashboard.getChildren().add(statisticsView);

        passengerAnimation = new PassengerAnimation();
        dashboard.getChildren().add(passengerAnimation);

        // SCROLLABLE DASHBOARD

        ScrollPane dashboardScroll =
                new ScrollPane(dashboard);

        dashboardScroll.setFitToWidth(true);
        dashboardScroll.setMinHeight(0);
        dashboardScroll.setMinWidth(0);

        dashboardScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        dashboardScroll.setStyle(
                "-fx-background: #eef2f7;" +
                        "-fx-background-color: #eef2f7;"
        );

        root.setCenter(dashboardScroll);

        // FIXED BOTTOM CONTROLS

        root.setBottom(createControls());

        controller.setOnUpdate(this::updateDashboard);

        updateDashboard();

        Scene scene = new Scene(root, 1000, 620);

        stage.setTitle("Airport Check-in Simulator");

        stage.setScene(scene);

        stage.setOnCloseRequest(
                event -> controller.stopSimulation()
        );

        // RESPONSIVE WINDOW SIZE

        Rectangle2D screen =
                Screen.getPrimary().getVisualBounds();

        double windowWidth = screen.getWidth() * 0.90;
        double windowHeight = screen.getHeight() * 0.90;

        stage.setMinWidth(
                Math.min(800, windowWidth)
        );

        stage.setMinHeight(
                Math.min(450, windowHeight)
        );

        stage.setMaximized(false);

        stage.setWidth(windowWidth);
        stage.setHeight(windowHeight);

        stage.setX(
                screen.getMinX() +
                        (screen.getWidth() - windowWidth) / 2
        );

        stage.setY(
                screen.getMinY() +
                        (screen.getHeight() - windowHeight) / 2
        );

        stage.setResizable(true);

        stage.show();
    }

    // CONFIGURATION INPUTS

    private VBox createConfigurationPanel() {

        VBox panel = new VBox(8);

        panel.setPadding(new Insets(12));

        Label heading =
                new Label("Simulation Configuration");

        heading.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;"
        );

        panel.getChildren().addAll(
                heading,
                new Label("Number of passengers"),
                passengerCount,
                new Label("Baggage probability (0 - 1)"),
                baggageProbability,
                new Separator()
        );

        SimulationConfig defaults =
                new SimulationConfig();

        distributions[0] = new DistributionInput(
                "Passenger Arrival",
                defaults.minArrivalTime,
                defaults.maxArrivalTime,
                defaults.constantArrivalTime,
                defaults.meanArrivalTime
        );

        panel.getChildren().add(distributions[0]);

        for (int i = 0; i < 4; i++) {

            distributions[i + 1] =
                    new DistributionInput(
                            serviceNames[i],
                            defaults.minServiceTime[i],
                            defaults.maxServiceTime[i],
                            defaults.constantServiceTime[i],
                            defaults.meanServiceTime[i]
                    );

            panel.getChildren().addAll(
                    new Separator(),
                    distributions[i + 1]
            );
        }

        return panel;
    }

    // SUMMARY CARDS

    private VBox createSummaryCard(
            String heading, Label value) {

        Label label = new Label(heading);

        label.setWrapText(true);

        value.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #17324d;"
        );

        VBox card = new VBox(5, label, value);

        card.setPadding(new Insets(12));

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // SERVICE POINT CARDS

    private VBox createServiceCard(int point) {

        Label name = new Label(serviceNames[point]);

        name.setWrapText(true);

        name.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        queueLabels[point] =
                new Label("Waiting: 0");

        serviceLabels[point] =
                new Label("Status: Available");

        servedLabels[point] =
                new Label("Served: 0");

        VBox card = new VBox(5,
                name,
                new Separator(),
                queueLabels[point],
                serviceLabels[point],
                servedLabels[point]
        );

        card.setPadding(new Insets(10));

        card.setPrefHeight(115);

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #dce3eb;" +
                        "-fx-border-radius: 10;"
        );

        return card;
    }

    // START, STOP, RESET AND SPEED CONTROLS

    private FlowPane createControls() {

        startButton.setStyle(
                "-fx-background-color: #16834b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        stopButton.setStyle(
                "-fx-background-color: #c0392b;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        resetButton.setStyle(
                "-fx-background-color: #526579;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;"
        );

        startButton.setPrefWidth(85);
        stopButton.setPrefWidth(85);
        resetButton.setPrefWidth(85);

        startButton.setOnAction(
                event -> startSimulation()
        );

        stopButton.setOnAction(
                event -> controller.stopSimulation()
        );

        resetButton.setOnAction(event -> {

            controller.resetSimulation();

            speedSlider.setValue(1);
        });

        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.setMajorTickUnit(1);
        speedSlider.setPrefWidth(180);

        Label speedLabel = new Label("1.0x");

        speedSlider.valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    controller.setSpeed(
                            newValue.doubleValue()
                    );

                    speedLabel.setText(
                            String.format(
                                    "%.1fx",
                                    newValue.doubleValue()
                            )
                    );
                }
        );

        HBox speedControls = new HBox(8,
                new Label("Simulation Speed:"),
                speedSlider,
                speedLabel
        );

        speedControls.setAlignment(Pos.CENTER);

        FlowPane controls = new FlowPane();

        controls.setHgap(12);
        controls.setVgap(8);

        controls.getChildren().addAll(
                startButton,
                stopButton,
                resetButton,
                speedControls
        );

        controls.setAlignment(Pos.CENTER);

        controls.setPadding(new Insets(10));

        controls.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #dce3eb;" +
                        "-fx-border-width: 1 0 0 0;"
        );

        return controls;
    }

    // READ INPUTS AND START SIMULATION

    private void startSimulation() {

        try {

            SimulationConfig config =
                    new SimulationConfig();

            config.numberOfPassengers =
                    Integer.parseInt(
                            passengerCount.getText().trim()
                    );

            config.baggageProbability =
                    Double.parseDouble(
                            baggageProbability.getText().trim()
                    );

            DistributionInput arrival =
                    distributions[0];

            config.arrivalDistribution =
                    arrival.getType();

            switch (arrival.getType()) {

                case "UNIFORM":

                    config.minArrivalTime =
                            arrival.getFirstInt();

                    config.maxArrivalTime =
                            arrival.getSecondInt();

                    break;

                case "CONSTANT":

                    config.constantArrivalTime =
                            arrival.getFirstInt();

                    break;

                case "EXPONENTIAL":

                    config.meanArrivalTime =
                            arrival.getFirstDouble();

                    break;
            }

            for (int i = 0; i < 4; i++) {

                DistributionInput input =
                        distributions[i + 1];

                config.serviceDistribution[i] =
                        input.getType();

                switch (input.getType()) {

                    case "UNIFORM":

                        config.minServiceTime[i] =
                                input.getFirstInt();

                        config.maxServiceTime[i] =
                                input.getSecondInt();

                        break;

                    case "CONSTANT":

                        config.constantServiceTime[i] =
                                input.getFirstInt();

                        break;

                    case "EXPONENTIAL":

                        config.meanServiceTime[i] =
                                input.getFirstDouble();

                        break;
                }
            }

            config.validate();

            // Allow automatic saving for the new simulation
            resultsSaved = false;

            controller.startSimulation(config);

        } catch (NumberFormatException exception) {

            showError(
                    "Please enter valid numeric values."
            );

        } catch (IllegalArgumentException exception) {

            showError(exception.getMessage());
        }
    }

    // UPDATE LIVE DASHBOARD

    private void updateDashboard() {

        statisticsView.update(
                controller.getEngine(),
                controller.getMetrics()
        );

        passengerAnimation.update(controller.getEngine());

        timeLabel.setText(
                String.format(
                        "%.1f min",
                        controller.getCurrentTime()
                )
        );

        completedLabel.setText(
                String.valueOf(
                        controller.getCompletedPassengers()
                )
        );

        for (int i = 0; i < 4; i++) {

            queueLabels[i].setText(
                    "Waiting: " +
                            controller.getQueueLength(i)
            );

            servedLabels[i].setText(
                    "Served: " +
                            controller.getPassengersServed(i)
            );

            boolean busy =
                    controller.isServiceBusy(i);

            serviceLabels[i].setText(
                    busy
                            ? "Status: Busy"
                            : "Status: Available"
            );

            serviceLabels[i].setStyle(
                    busy
                            ? "-fx-text-fill: #c0392b;"
                            : "-fx-text-fill: #16834b;"
            );
        }

        boolean running = controller.isRunning();

        startButton.setDisable(running);

        stopButton.setDisable(!running);

        resetButton.setDisable(
                controller.getEngine() == null
        );

        configurationPanel.setDisable(running);

        if (running) {

            statusLabel.setText("Status: Running");

            statusLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-text-fill: #16834b;"
            );

        } else if (controller.isFinished()) {

            statusLabel.setText(
                    "Status: Simulation Completed"
            );

            statusLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-text-fill: #16834b;"
            );

        } else if (controller.getEngine() != null) {

            statusLabel.setText("Status: Stopped");

            statusLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-text-fill: #c0392b;"
            );

        } else {

            statusLabel.setText("Status: Ready");

            statusLabel.setStyle(
                    "-fx-font-weight: bold;" +
                            "-fx-text-fill: #17324d;"
            );
        }

        // AUTOMATIC CSV RESULTS SAVING

        if (controller.isFinished() && !resultsSaved) {

            resultsSaved = true;

            try {

                SimulationResults results =
                        new SimulationResults(
                                controller.getEngine(),
                                controller.getMetrics()
                        );

                boolean saved = results.saveToCsv(
                        Path.of("results/simulation_results.csv")
                );

                if (saved) {

                    statusLabel.setText(
                            "Status: Completed - Results Saved"
                    );

                    System.out.println(
                            "GUI simulation results saved successfully."
                    );

                } else {

                    System.out.println(
                            "Duplicate results were not saved."
                    );
                }

            } catch (IOException exception) {

                statusLabel.setText(
                        "Status: Completed - CSV Saving Failed"
                );

                System.err.println(
                        "Could not save GUI simulation results: "
                                + exception.getMessage()
                );
            }
        }
    }

    // INPUT VALIDATION ERROR

    private void showError(String message) {

        Alert alert = new Alert(
                Alert.AlertType.ERROR
        );

        alert.setTitle("Invalid Input");

        alert.setHeaderText(
                "Check simulation parameters"
        );

        alert.setContentText(message);

        alert.showAndWait();
    }

    // DISTRIBUTION INPUT COMPONENT

    private static class DistributionInput extends VBox {

        private final ComboBox<String> type =
                new ComboBox<>();

        private final TextField first =
                new TextField();

        private final TextField second =
                new TextField();

        private final Label firstLabel =
                new Label();

        private final Label secondLabel =
                new Label();

        private final int min;
        private final int max;
        private final int constant;
        private final double mean;

        DistributionInput(
                String name,
                int min,
                int max,
                int constant,
                double mean) {

            this.min = min;
            this.max = max;
            this.constant = constant;
            this.mean = mean;

            setSpacing(5);

            Label heading = new Label(name);

            heading.setStyle(
                    "-fx-font-weight: bold;"
            );

            type.getItems().addAll(
                    "UNIFORM",
                    "CONSTANT",
                    "EXPONENTIAL"
            );

            type.setMaxWidth(Double.MAX_VALUE);

            type.setValue("UNIFORM");

            getChildren().addAll(
                    heading,
                    type,
                    firstLabel,
                    first,
                    secondLabel,
                    second
            );

            type.setOnAction(
                    event -> updateFields()
            );

            updateFields();
        }

        private void updateFields() {

            boolean uniform =
                    getType().equals("UNIFORM");

            second.setVisible(uniform);
            second.setManaged(uniform);

            secondLabel.setVisible(uniform);
            secondLabel.setManaged(uniform);

            switch (getType()) {

                case "UNIFORM":

                    firstLabel.setText(
                            "Minimum time (min)"
                    );

                    secondLabel.setText(
                            "Maximum time (min)"
                    );

                    first.setText(
                            String.valueOf(min)
                    );

                    second.setText(
                            String.valueOf(max)
                    );

                    break;

                case "CONSTANT":

                    firstLabel.setText(
                            "Fixed time (min)"
                    );

                    first.setText(
                            String.valueOf(constant)
                    );

                    break;

                case "EXPONENTIAL":

                    firstLabel.setText(
                            "Mean time (min)"
                    );

                    first.setText(
                            String.valueOf(mean)
                    );

                    break;
            }
        }

        String getType() {

            return type.getValue();
        }

        int getFirstInt() {

            return Integer.parseInt(
                    first.getText().trim()
            );
        }

        int getSecondInt() {

            return Integer.parseInt(
                    second.getText().trim()
            );
        }

        double getFirstDouble() {

            return Double.parseDouble(
                    first.getText().trim()
            );
        }
    }

    public static void main(String[] args) {

        launch(args);
    }
}