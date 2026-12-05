import javafx.animation.TranslateTransition;
import javafx.animation.Interpolator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Visualizes passenger movement inside the airport terminal.
 */
public class PassengerAnimation extends VBox {

    private final Pane airport = new Pane();

    private final Group floor = new Group();
    private final Group routes = new Group();

    private final Map<Integer, StackPane> passengers =
            new HashMap<>();

    private final Map<Integer, TranslateTransition> transitions =
            new HashMap<>();

    private final Map<Integer, Double> targetX =
            new HashMap<>();

    private final Map<Integer, Double> targetY =
            new HashMap<>();

    private final Map<Integer, Color> targetColors =
            new HashMap<>();

    private final Set<Integer> departing = new HashSet<>();

    private SimulationEngine previousEngine;

    private final String[] names = {
            "01  Self Check-in Kiosk",
            "02  Check-in Counter",
            "03  Baggage Drop",
            "04  Security Check"
    };

    private final double[] stationX = {
            120, 120, 380, 640
    };

    private final double[] stationY = {
            120, 380, 250, 250
    };

    private final Rectangle[] stationBoxes = new Rectangle[4];
    private final Group[] stations = new Group[4];
    private final Label[] waitingLabels = new Label[4];
    private final Label[] statusLabels = new Label[4];
    private final Circle[] statusLights = new Circle[4];

    private final Group arrival = new Group();
    private final Group departure = new Group();

    private Label timeLabel;
    private Label activeLabel;
    private Label completedLabel;
    private Label gateCount;

    private Circle scannerLight;

    private double middleY = 300;

    private static final double WIDTH = 1040;
    private static final double STATION_WIDTH = 210;
    private static final int COLUMNS = 6;
    private static final double ROW_HEIGHT = 48;

    private static final Color NAVY =
            Color.web("#18374A");

    private static final Color GREY =
            Color.web("#64748B");

    /**
     * Creates the horizontal airport animation.
     */
    public PassengerAnimation() {

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Live Airport Animation");

        title.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #18374A;"
        );

        Label legend = new Label(
                "Blue: Moving | Orange: Waiting | Green: In service"
        );

        legend.setWrapText(true);

        airport.setPrefSize(WIDTH, 650);
        airport.setMinSize(WIDTH, 650);

        airport.setStyle(
                "-fx-background-color: #EDF2F5;"
        );

        floor.setManaged(false);
        routes.setManaged(false);

        floor.setMouseTransparent(true);
        routes.setMouseTransparent(true);

        airport.getChildren().addAll(floor, routes);

        createInformationBoard();
        createArrival();

        for (int i = 0; i < 4; i++) {
            createStation(i);
        }

        createDeparture();

        resizeStations(null);

        ScrollPane scroll = new ScrollPane(airport);

        scroll.setFitToWidth(false);
        scroll.setFitToHeight(false);
        scroll.setPannable(true);
        scroll.setPrefViewportWidth(760);
        scroll.setPrefViewportHeight(650);
        scroll.setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(title, legend, scroll);
    }

    /**
     * Creates a rounded rectangle.
     */
    private Rectangle block(
            double x,
            double y,
            double width,
            double height,
            Color color) {

        Rectangle rectangle =
                new Rectangle(x, y, width, height);

        rectangle.setFill(color);
        rectangle.setArcWidth(8);
        rectangle.setArcHeight(8);

        return rectangle;
    }

    /**
     * Creates a styled text label.
     */
    private Label label(
            String text,
            double x,
            double y,
            int size,
            String color) {

        Label label = new Label(text);

        label.setLayoutX(x);
        label.setLayoutY(y);

        label.setStyle(
                "-fx-font-size: " + size + "px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + color + ";"
        );

        return label;
    }

    /**
     * Creates the live airport information board.
     */
    private void createInformationBoard() {

        Rectangle board =
                block(15, 15, WIDTH - 30, 70, NAVY);

        Label terminal = label(
                "AIRPORT TERMINAL 01",
                35, 25, 20, "white"
        );

        Label subtitle = label(
                "Live passenger flow",
                35, 52, 12, "#B5CBD8"
        );

        Label timeTitle = label(
                "SIMULATION TIME",
                450, 25, 11, "#B5CBD8"
        );

        timeLabel = label(
                "0 min",
                450, 43, 20, "white"
        );

        Label activeTitle = label(
                "IN TERMINAL",
                670, 25, 11, "#B5CBD8"
        );

        activeLabel = label(
                "0",
                670, 43, 20, "white"
        );

        Label completedTitle = label(
                "COMPLETED",
                870, 25, 11, "#B5CBD8"
        );

        completedLabel = label(
                "0",
                870, 43, 20, "#86EFAC"
        );

        airport.getChildren().addAll(
                board,
                terminal,
                subtitle,
                timeTitle,
                timeLabel,
                activeTitle,
                activeLabel,
                completedTitle,
                completedLabel
        );
    }

    /**
     * Creates the airport entrance with glass doors.
     */
    private void createArrival() {

        Rectangle wall = block(
                0, 0, 70, 120,
                Color.web("#C6E1EB")
        );

        wall.setStroke(Color.web("#7195A8"));

        Rectangle door1 = block(
                6, 8, 28, 104,
                Color.web("#DDF1FA")
        );

        Rectangle door2 = block(
                36, 8, 28, 104,
                Color.web("#DDF1FA")
        );

        door1.setStroke(GREY);
        door2.setStroke(GREY);

        Line handle1 = new Line(27, 50, 27, 70);
        Line handle2 = new Line(43, 50, 43, 70);

        handle1.setStroke(GREY);
        handle2.setStroke(GREY);

        handle1.setStrokeWidth(3);
        handle2.setStrokeWidth(3);

        Label title = label(
                "ARRIVAL",
                5, -25, 12, "#18374A"
        );

        arrival.getChildren().addAll(
                wall,
                door1,
                door2,
                handle1,
                handle2,
                title
        );

        arrival.setLayoutX(15);

        airport.getChildren().add(arrival);
    }

    /**
     * Creates a numbered airport service station.
     */
    private void createStation(int point) {

        Group station = new Group();

        Rectangle background = block(
                0, 0,
                STATION_WIDTH, 210,
                Color.WHITE
        );

        background.setStroke(
                Color.web("#AFC3CF")
        );

        stationBoxes[point] = background;

        Rectangle header = block(
                0, 0,
                STATION_WIDTH, 30,
                Color.web("#D8E6ED")
        );

        Label name = label(
                names[point],
                8, 6, 12, "#18374A"
        );

        Circle light = new Circle(
                12, 45, 5,
                Color.LIMEGREEN
        );

        statusLights[point] = light;

        statusLabels[point] = label(
                "Available",
                23, 36, 11, "#15803D"
        );

        Label service = label(
                "In service",
                10, 65, 11, "#475569"
        );

        waitingLabels[point] = label(
                "Waiting: 0",
                10, 120, 12, "#334155"
        );

        Group equipment = createEquipment(point);

        equipment.setLayoutX(140);
        equipment.setLayoutY(48);

        Line barrier = new Line(
                10, 145, 200, 145
        );

        barrier.setStroke(
                Color.web("#7892A6")
        );

        barrier.setStrokeWidth(2);

        Circle post1 = new Circle(
                10, 145, 3.5, GREY
        );

        Circle post2 = new Circle(
                105, 145, 3.5, GREY
        );

        Circle post3 = new Circle(
                200, 145, 3.5, GREY
        );

        station.getChildren().addAll(
                background,
                header,
                name,
                light,
                statusLabels[point],
                service,
                waitingLabels[point],
                equipment,
                barrier,
                post1,
                post2,
                post3
        );

        stations[point] = station;

        station.setLayoutX(stationX[point]);
        station.setLayoutY(stationY[point]);

        airport.getChildren().add(station);
    }

    /**
     * Creates airport equipment using JavaFX shapes.
     */
    private Group createEquipment(int point) {

        Group equipment = new Group();

        Color dark = Color.web("#334155");
        Color screen = Color.web("#93C5FD");

        if (point == 0) {

            // Self check-in kiosk
            Rectangle machine =
                    block(8, 0, 30, 55, dark);

            Rectangle display =
                    block(13, 6, 20, 25, screen);

            Rectangle ticketSlot =
                    block(16, 38, 14, 4, Color.WHITE);

            Rectangle base =
                    block(2, 55, 42, 5, GREY);

            Line screenLine1 =
                    new Line(17, 13, 29, 13);

            Line screenLine2 =
                    new Line(17, 19, 26, 19);

            screenLine1.setStroke(Color.STEELBLUE);
            screenLine2.setStroke(Color.STEELBLUE);

            equipment.getChildren().addAll(
                    machine,
                    display,
                    ticketSlot,
                    base,
                    screenLine1,
                    screenLine2
            );

        } else if (point == 1) {

            // Staffed check-in counter
            Circle head = new Circle(
                    34, 8, 7,
                    Color.web("#F2C39E")
            );

            Rectangle staff = block(
                    25, 16, 18, 24,
                    Color.STEELBLUE
            );

            Rectangle desk =
                    block(0, 34, 58, 25, GREY);

            Rectangle deskTop =
                    block(0, 30, 58, 6, dark);

            Rectangle monitor =
                    block(5, 13, 18, 13, dark);

            Rectangle monitorScreen =
                    block(8, 16, 12, 7, screen);

            Line stand =
                    new Line(14, 26, 14, 30);

            stand.setStroke(dark);
            stand.setStrokeWidth(3);

            Label deskText = label(
                    "CHECK-IN",
                    6, 40, 8, "white"
            );

            equipment.getChildren().addAll(
                    head,
                    staff,
                    monitor,
                    monitorScreen,
                    stand,
                    desk,
                    deskTop,
                    deskText
            );

        } else if (point == 2) {

            // Baggage conveyor belt
            Rectangle belt =
                    block(0, 34, 58, 15, dark);

            belt.setArcWidth(15);
            belt.setArcHeight(15);

            equipment.getChildren().add(belt);

            for (int i = 0; i < 5; i++) {

                Circle roller = new Circle(
                        7 + i * 11,
                        41,
                        5,
                        Color.LIGHTGRAY
                );

                equipment.getChildren().add(roller);
            }

            Rectangle suitcase = block(
                    17, 10, 26, 24,
                    Color.SADDLEBROWN
            );

            Rectangle handle =
                    new Rectangle(24, 5, 12, 6);

            handle.setFill(Color.TRANSPARENT);
            handle.setStroke(dark);
            handle.setStrokeWidth(2);

            Line stripe1 =
                    new Line(23, 12, 23, 32);

            Line stripe2 =
                    new Line(37, 12, 37, 32);

            stripe1.setStroke(Color.BURLYWOOD);
            stripe2.setStroke(Color.BURLYWOOD);

            Line leg1 =
                    new Line(8, 49, 8, 58);

            Line leg2 =
                    new Line(50, 49, 50, 58);

            leg1.setStroke(dark);
            leg2.setStroke(dark);

            leg1.setStrokeWidth(4);
            leg2.setStrokeWidth(4);

            equipment.getChildren().addAll(
                    suitcase,
                    handle,
                    stripe1,
                    stripe2,
                    leg1,
                    leg2
            );

        } else if (point == 3) {

            // Security metal detector
            Rectangle left =
                    block(5, 0, 9, 60, GREY);

            Rectangle right =
                    block(43, 0, 9, 60, GREY);

            Rectangle top =
                    block(5, 0, 47, 10, dark);

            scannerLight = new Circle(
                    28, 5, 3,
                    Color.LIMEGREEN
            );

            Rectangle scannerFloor = block(
                    2, 58, 53, 4,
                    Color.LIGHTGRAY
            );

            equipment.getChildren().addAll(
                    left,
                    right,
                    top,
                    scannerLight,
                    scannerFloor
            );
        }

        equipment.setMouseTransparent(true);

        return equipment;
    }

    /**
     * Creates the departure gate and airplane.
     */
    private void createDeparture() {

        Rectangle gate = block(
                0, 0, 135, 170,
                Color.web("#DCE8EE")
        );

        gate.setStroke(
                Color.web("#AFC3CF")
        );

        Rectangle header = block(
                0, 0, 135, 30, NAVY
        );

        Label title = label(
                "GATE A01",
                32, 6, 13, "white"
        );

        // Airplane body and wings
        Polygon plane = new Polygon(
                10.0, 30.0,
                35.0, 30.0,
                22.0, 5.0,
                33.0, 5.0,
                53.0, 30.0,
                78.0, 30.0,
                90.0, 36.0,
                78.0, 42.0,
                53.0, 42.0,
                33.0, 67.0,
                22.0, 67.0,
                35.0, 42.0,
                10.0, 42.0,
                2.0, 54.0,
                -5.0, 54.0,
                0.0, 36.0,
                -5.0, 18.0,
                2.0, 18.0
        );

        plane.setFill(Color.WHITE);
        plane.setStroke(GREY);
        plane.setStrokeWidth(1.5);

        plane.setLayoutX(23);
        plane.setLayoutY(45);
        plane.setRotate(-25);

        gateCount = label(
                "0 completed",
                15, 125, 12, "#15803D"
        );

        departure.getChildren().addAll(
                gate,
                header,
                title,
                plane,
                gateCount
        );

        departure.setLayoutX(890);

        airport.getChildren().add(departure);
    }

    /**
     * Draws the tiled airport floor.
     */
    private void drawFloor(double height) {

        floor.getChildren().clear();

        for (int x = 40; x < WIDTH; x += 40) {

            Line line = new Line(
                    x, 0, x, height
            );

            line.setStroke(
                    Color.web("#DCE4EA")
            );

            floor.getChildren().add(line);
        }

        for (int y = 40; y < height; y += 40) {

            Line line = new Line(
                    0, y, WIDTH, y
            );

            line.setStroke(
                    Color.web("#DCE4EA")
            );

            floor.getChildren().add(line);
        }
    }

    /**
     * Draws a route line.
     */
    private void routeLine(
            double x1,
            double y1,
            double x2,
            double y2,
            boolean dashed) {

        Line line = new Line(
                x1, y1, x2, y2
        );

        line.setStroke(
                Color.web("#7892A6")
        );

        line.setStrokeWidth(2.5);

        if (dashed) {
            line.getStrokeDashArray()
                    .addAll(6.0, 5.0);
        }

        routes.getChildren().add(line);
    }

    /**
     * Draws a right-facing arrow.
     */
    private void arrow(
            double x1,
            double y,
            double x2,
            boolean dashed) {

        routeLine(x1, y, x2, y, dashed);

        Polygon head = new Polygon(
                x2, y,
                x2 - 9, y - 5,
                x2 - 9, y + 5
        );

        head.setFill(
                Color.web("#7892A6")
        );

        routes.getChildren().add(head);
    }

    /**
     * Draws the passenger routes.
     */
    private void drawRoutes() {

        routes.getChildren().clear();

        double kioskY = stationY[0] + 85;
        double counterY = stationY[1] + 85;

        double upperBypass = 105;

        double lowerBypass = Math.max(
                stationY[1]
                        + stationBoxes[1].getHeight(),
                Math.max(
                        stationY[2]
                                + stationBoxes[2].getHeight(),
                        stationY[3]
                                + stationBoxes[3].getHeight()
                )
        ) + 35;

        // Arrival to check-in stations
        routeLine(
                85, middleY, 100, middleY, false
        );

        routeLine(
                100, kioskY, 100, counterY, false
        );

        arrow(100, kioskY, 120, false);
        arrow(100, counterY, 120, false);

        // Check-in stations to baggage drop
        routeLine(
                330, kioskY, 350, kioskY, false
        );

        routeLine(
                330, counterY, 350, counterY, false
        );

        routeLine(
                350, kioskY, 350, counterY, false
        );

        arrow(350, middleY, 380, false);

        // Baggage drop to security
        arrow(590, middleY, 640, false);

        // Security to departure
        arrow(850, middleY, 890, false);

        // Without-baggage route from kiosk
        routeLine(
                340, kioskY,
                340, upperBypass,
                true
        );

        routeLine(
                340, upperBypass,
                620, upperBypass,
                true
        );

        routeLine(
                620, upperBypass,
                620, middleY - 25,
                true
        );

        arrow(
                620, middleY - 25, 640, true
        );

        // Without-baggage route from counter
        routeLine(
                340, counterY,
                340, lowerBypass,
                true
        );

        routeLine(
                340, lowerBypass,
                620, lowerBypass,
                true
        );

        routeLine(
                620, lowerBypass,
                620, middleY + 25,
                true
        );

        arrow(
                620, middleY + 25, 640, true
        );

        Label upperText = label(
                "Without baggage",
                420, upperBypass - 17,
                11, "#64748B"
        );

        Label lowerText = label(
                "Without baggage",
                420, lowerBypass + 5,
                11, "#64748B"
        );

        routes.getChildren().addAll(
                upperText,
                lowerText
        );
    }

    /**
     * Creates a human-shaped passenger with an ID.
     */
    private StackPane createPassenger(int id) {

        Pane person = new Pane();

        person.setPrefSize(28, 44);
        person.setMinSize(28, 44);
        person.setMaxSize(28, 44);

        Circle head = new Circle(
                14, 6, 5.5,
                Color.web("#F2C39E")
        );

        Circle hair = new Circle(
                14, 3.5, 3.5,
                Color.web("#49352A")
        );

        Rectangle body = block(
                7, 13, 14, 17,
                Color.DODGERBLUE
        );

        Line leftArm =
                new Line(8, 15, 3, 25);

        Line rightArm =
                new Line(20, 15, 25, 25);

        leftArm.setStroke(Color.DODGERBLUE);
        rightArm.setStroke(Color.DODGERBLUE);

        leftArm.setStrokeWidth(4);
        rightArm.setStrokeWidth(4);

        Line leftLeg =
                new Line(11, 29, 10, 38);

        Line rightLeg =
                new Line(17, 29, 18, 38);

        leftLeg.setStroke(Color.DARKSLATEGRAY);
        rightLeg.setStroke(Color.DARKSLATEGRAY);

        leftLeg.setStrokeWidth(5);
        rightLeg.setStrokeWidth(5);

        Rectangle leftShoe =
                block(6, 37, 7, 4, Color.BLACK);

        Rectangle rightShoe =
                block(16, 37, 7, 4, Color.BLACK);

        Label number = label(
                String.valueOf(id),
                4, 15, 8, "white"
        );

        number.setPrefWidth(20);
        number.setAlignment(Pos.CENTER);

        person.getChildren().addAll(
                leftLeg,
                rightLeg,
                leftShoe,
                rightShoe,
                leftArm,
                rightArm,
                body,
                head,
                hair,
                number
        );

        person.getProperties().put(
                "body", body
        );

        person.getProperties().put(
                "leftArm", leftArm
        );

        person.getProperties().put(
                "rightArm", rightArm
        );

        StackPane passenger = new StackPane(person);

        passenger.setManaged(false);
        passenger.resize(28, 44);

        passenger.setTranslateX(40);
        passenger.setTranslateY(middleY - 20);

        airport.getChildren().add(passenger);

        return passenger;
    }

    /**
     * Changes the passenger colour.
     */
    private void setColor(
            StackPane passenger, Color color) {

        Pane person =
                (Pane) passenger.getChildren().get(0);

        Rectangle body = (Rectangle)
                person.getProperties().get("body");

        Line leftArm = (Line)
                person.getProperties().get("leftArm");

        Line rightArm = (Line)
                person.getProperties().get("rightArm");

        body.setFill(color);
        leftArm.setStroke(color);
        rightArm.setStroke(color);
    }

    /**
     * Resizes stations according to queue lengths.
     */
    private void resizeStations(
            SimulationEngine engine) {

        double[] heights = new double[4];

        for (int i = 0; i < 4; i++) {

            int queueSize = engine == null
                    ? 0
                    : engine.getWaitingPassengerIds(i).size();

            int rows = (int) Math.ceil(
                    queueSize / (double) COLUMNS
            );

            heights[i] = Math.max(
                    210,
                    160 + rows * ROW_HEIGHT
            );

            stationBoxes[i].setHeight(heights[i]);
        }

        stationY[0] = 125;

        stationY[1] =
                stationY[0] + heights[0] + 60;

        middleY = (
                stationY[0] + 85
                        + stationY[1] + 85
        ) / 2;

        stationY[2] = middleY - 85;
        stationY[3] = middleY - 85;

        for (int i = 0; i < 4; i++) {

            stations[i].setLayoutY(stationY[i]);
        }

        arrival.setLayoutY(middleY - 60);

        departure.setLayoutY(middleY - 85);

        double requiredHeight = 650;

        for (int i = 0; i < 4; i++) {

            requiredHeight = Math.max(
                    requiredHeight,
                    stationY[i] + heights[i] + 80
            );
        }

        airport.setPrefHeight(requiredHeight);
        airport.setMinHeight(requiredHeight);

        drawFloor(requiredHeight);
        drawRoutes();
    }

    /**
     * Updates waiting counts and service indicators.
     */
    private void updateStationStatus(
            SimulationEngine engine, int point) {

        int waiting =
                engine.getWaitingPassengerIds(point).size();

        boolean busy =
                engine.getCurrentPassengerId(point) != -1;

        waitingLabels[point].setText(
                "Waiting: " + waiting
        );

        if (busy) {

            statusLights[point].setFill(
                    Color.web("#EF4444")
            );

            statusLabels[point].setText("Busy");

            statusLabels[point].setStyle(
                    "-fx-font-size: 11px;" +
                            "-fx-text-fill: #DC2626;"
            );

        } else {

            statusLights[point].setFill(
                    Color.LIMEGREEN
            );

            statusLabels[point].setText("Available");

            statusLabels[point].setStyle(
                    "-fx-font-size: 11px;" +
                            "-fx-text-fill: #15803D;"
            );
        }

        if (point == 3) {

            scannerLight.setFill(
                    busy
                            ? Color.LIMEGREEN
                            : Color.LIGHTGRAY
            );
        }
    }

    /**
     * Moves a passenger smoothly to a new position.
     */
    private void movePassenger(
            int id,
            double x,
            double y,
            Color color,
            boolean removeAfter) {

        StackPane passenger = passengers.computeIfAbsent(
                id, this::createPassenger
        );

        if (!removeAfter
                && targetX.containsKey(id)
                && targetX.get(id) == x
                && targetY.get(id) == y
                && color.equals(targetColors.get(id))) {

            return;
        }

        targetX.put(id, x);
        targetY.put(id, y);
        targetColors.put(id, color);

        TranslateTransition previous =
                transitions.remove(id);

        if (previous != null) {

            double currentX =
                    passenger.getTranslateX();

            double currentY =
                    passenger.getTranslateY();

            previous.stop();

            passenger.setTranslateX(currentX);
            passenger.setTranslateY(currentY);
        }

        setColor(passenger, Color.DODGERBLUE);

        TranslateTransition movement =
                new TranslateTransition(
                        Duration.millis(350),
                        passenger
                );

        movement.setToX(x);
        movement.setToY(y);

        movement.setInterpolator(
                Interpolator.EASE_BOTH
        );

        movement.setOnFinished(event -> {

            transitions.remove(id);

            if (removeAfter) {

                airport.getChildren().remove(passenger);

                passengers.remove(id);
                departing.remove(id);

                targetX.remove(id);
                targetY.remove(id);
                targetColors.remove(id);

            } else {

                setColor(passenger, color);
            }
        });

        transitions.put(id, movement);

        movement.play();
    }

    /**
     * Clears passengers and resets the airport.
     */
    private void clearPassengers() {

        for (TranslateTransition transition :
                transitions.values()) {

            transition.stop();
        }

        transitions.clear();

        airport.getChildren().removeAll(
                passengers.values()
        );

        passengers.clear();
        departing.clear();

        targetX.clear();
        targetY.clear();
        targetColors.clear();

        timeLabel.setText("0 min");
        activeLabel.setText("0");
        completedLabel.setText("0");
        gateCount.setText("0 completed");

        scannerLight.setFill(Color.LIGHTGRAY);

        for (int i = 0; i < 4; i++) {

            waitingLabels[i].setText("Waiting: 0");

            statusLights[i].setFill(
                    Color.LIMEGREEN
            );

            statusLabels[i].setText("Available");

            statusLabels[i].setStyle(
                    "-fx-font-size: 11px;" +
                            "-fx-text-fill: #15803D;"
            );
        }
    }

    /**
     * Updates the airport using the current simulation state.
     *
     * @param engine current simulation engine
     */
    public void update(SimulationEngine engine) {

        if (engine != previousEngine) {

            clearPassengers();

            previousEngine = engine;
        }

        if (engine == null) {

            resizeStations(null);

            return;
        }

        resizeStations(engine);

        timeLabel.setText(
                String.format(
                        "%.1f min",
                        engine.getCurrentTime()
                )
        );

        int completed =
                engine.getCompletedPassengers();

        completedLabel.setText(
                String.valueOf(completed)
        );

        gateCount.setText(
                completed + " completed"
        );

        Set<Integer> activeIds = new HashSet<>();

        for (int i = 0; i < 4; i++) {

            updateStationStatus(engine, i);

            int position = 0;

            for (int id :
                    engine.getWaitingPassengerIds(i)) {

                activeIds.add(id);

                double x = stationX[i] + 10
                        + (position % COLUMNS) * 32;

                double y = stationY[i] + 155
                        + (position / COLUMNS)
                        * ROW_HEIGHT;

                movePassenger(
                        id,
                        x,
                        y,
                        Color.ORANGE,
                        false
                );

                position++;
            }

            int currentId =
                    engine.getCurrentPassengerId(i);

            if (currentId != -1) {

                activeIds.add(currentId);

                movePassenger(
                        currentId,
                        stationX[i] + 100,
                        stationY[i] + 60,
                        Color.FORESTGREEN,
                        false
                );
            }
        }

        activeLabel.setText(
                String.valueOf(activeIds.size())
        );

        for (int id :
                new HashSet<>(passengers.keySet())) {

            if (!activeIds.contains(id)
                    && !departing.contains(id)) {

                departing.add(id);

                movePassenger(
                        id,
                        945,
                        middleY + 20,
                        Color.FORESTGREEN,
                        true
                );
            }
        }
    }
}