import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
/**
 * Displays simulation statistics and performance charts
 * in the JavaFX graphical user interface.
 */
public class StatisticsView extends VBox {

    private final Label waitingTime = new Label();
    private final Label serviceTime = new Label();
    private final Label throughput = new Label();

    private final XYChart.Series<String, Number> utilization =
            new XYChart.Series<>();

    private final XYChart.Series<String, Number> averageTimes =
            new XYChart.Series<>();

    public StatisticsView() {

        setSpacing(10);
        setPadding(new Insets(15));

        Label title = new Label("Simulation Statistics");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // Utilization chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis(0, 100, 20);

        xAxis.setLabel("Service Points");
        yAxis.setLabel("Utilization (%)");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setTitle("Service Point Utilization");
        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setPrefHeight(300);

        String[] names = {
                "Kiosk",
                "Counter",
                "Baggage",
                "Security"
        };

        for (String name : names) {
            utilization.getData().add(
                    new XYChart.Data<>(name, 0)
            );
        }

        chart.getData().add(utilization);

        // Average waiting and service time chart
        CategoryAxis timeXAxis = new CategoryAxis();
        NumberAxis timeYAxis = new NumberAxis();

        timeXAxis.setLabel("Performance Measures");
        timeYAxis.setLabel("Time (minutes)");

        BarChart<String, Number> timeChart =
                new BarChart<>(timeXAxis, timeYAxis);

        timeChart.setTitle("Average Passenger Time");
        timeChart.setAnimated(false);
        timeChart.setLegendVisible(false);
        timeChart.setPrefHeight(280);

        averageTimes.getData().add(
                new XYChart.Data<>("Waiting Time", 0)
        );

        averageTimes.getData().add(
                new XYChart.Data<>("Service Time", 0)
        );

        timeChart.getData().add(averageTimes);

        getChildren().addAll(
                title,
                waitingTime,
                serviceTime,
                throughput,
                chart,
                timeChart
        );

        update(null, null);
    }

    public void update(SimulationEngine engine,
                       SimulationMetrics metrics) {

        if (engine == null || metrics == null) {

            waitingTime.setText("Average waiting time: 0 min");
            serviceTime.setText("Average service time: 0 min");
            throughput.setText("Throughput: 0 passengers/hour");

            for (int i = 0; i < 4; i++) {
                utilization.getData().get(i).setYValue(0);
            }

            averageTimes.getData().get(0).setYValue(0);
            averageTimes.getData().get(1).setYValue(0);

            return;
        }

        Statistics stats = new Statistics(engine);

        double averageWaiting = stats.getAverageWaitingTime();
        double averageService = stats.getAverageServiceTime();

        waitingTime.setText(String.format(
                "Average waiting time: %.2f min",
                averageWaiting
        ));

        serviceTime.setText(String.format(
                "Average service time: %.2f min",
                averageService
        ));

        throughput.setText(String.format(
                "Throughput: %.2f passengers/hour",
                stats.getThroughput()
        ));

        for (int i = 0; i < 4; i++) {
            utilization.getData().get(i).setYValue(
                    stats.getUtilization(i, metrics)
            );
        }

        // Update average time chart
        averageTimes.getData().get(0).setYValue(averageWaiting);
        averageTimes.getData().get(1).setYValue(averageService);
    }
}