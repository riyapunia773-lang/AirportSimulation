# Airport Simulation - User Manual

## 1. Introduction

Airport Simulation is a Java application that shows how passengers move through different service points at an airport. Users can run the simulation, observe passenger movement and check how much time passengers spend waiting and receiving services.

The application also provides statistics and charts to help users understand airport service performance.

## 2. System Requirements

- Java JDK compatible with the project configuration
- IntelliJ IDEA
- Maven
- JavaFX

The Maven dependencies are configured in the `pom.xml` file.

## 3. How to Open the Project

1. Download or clone the AirportSimulation project from GitHub.
2. Open the project folder in IntelliJ IDEA.
3. Load the Maven project and its dependencies.
4. Check that the correct Java SDK is selected.

## 4. How to Start the Application

The application can be started directly from IntelliJ IDEA.

1. Open the Maven panel on the right side.
2. Expand AirportSimulation.
3. Expand Plugins.
4. Expand javafx.
5. Double-click `javafx:run`.

The Airport Check-in Simulator window will open.

If Maven is installed and configured in the system, the application can also be started using the following terminal command:

`mvn javafx:run`

## 5. Airport Service Points

The simulator contains four service points:

- Self Check-in Kiosk
- Check-in Counter
- Baggage Drop
- Security Check

Passengers first use either the self check-in kiosk or the check-in counter. Passengers with baggage go through baggage drop, while passengers without baggage can skip this step. All passengers go through security before reaching the gate.

## 6. Simulation Settings

The simulation settings are available on the left side of the application window.

Users can configure:

- Number of passengers
- Baggage probability
- Passenger arrival time distribution
- Service time distributions
- Distribution parameters, such as minimum and maximum times

Baggage probability must be between 0 and 1. For example, a value of 0.5 represents a 50% probability of having baggage.

## 7. Simulation Controls

The control buttons are located at the bottom of the window.

- **Start:** Starts the simulation.
- **Stop:** Stops the running simulation.
- **Reset:** Resets the simulation.
- **Simulation Speed:** Changes the speed from 0.5x to 5.0x.

To complete a full simulation, press Start and allow the simulation to finish. The status will show "Simulation Completed".

## 8. Live Simulation and Statistics

During the simulation, users can view the simulation time, completed passengers, waiting passengers and the status of each service point.

The statistics section displays:

- Average waiting time
- Average service time
- Throughput
- Service point utilization

The application also displays two charts:

- Service Point Utilization
- Average Passenger Time

Users can scroll down to view these charts.

## 9. Live Airport Animation

The airport animation shows passenger routes between the service points.

Different colors represent different passenger states:

- Blue: Moving
- Orange: Waiting
- Green: In service

The animation also displays the simulation time, the number of passengers inside the terminal and the number of completed passengers.

## 10. Example Simulation Run

During my testing, I ran the graphical simulator with 20 passengers and a baggage probability of 0.5. I increased the simulation speed to 5.0x and allowed the simulation to finish.

The following results were displayed:

| Measurement | Result |
|---|---|
| Number of passengers | 20 |
| Completed passengers | 20 |
| Simulation time | 119 minutes |
| Average waiting time | 33.15 minutes |
| Average service time | 10.95 minutes |
| Throughput | 10.08 passengers/hour |

All 20 passengers completed the simulation. The security check had the highest utilization in this run.

The results may be different in another run because the simulation uses random values.

## 11. CSV Data Storage

The project includes basic CSV storage and detailed simulation result storage.

To save results using the graphical interface, start the simulation and let it finish. When the status shows "Completed - Results Saved", open the results folder to view the CSV file. You do not need to run Main.java separately.

To save detailed results using the console version:

1. Open the `src` folder in IntelliJ IDEA.
2. Find `Main.java`.
3. Right-click Main and select Run 'Main.main()'.
4. Open the `results` folder after the program finishes.
5. Open `simulation_results.csv`.

File location:

`results/simulation_results.csv`

The CSV file includes information such as the result ID, simulation time, completed passengers, service point names, passengers served, waiting time, service time and busy time.

During a separate console test, 20 passengers completed the simulation in 121 minutes, and the detailed results were saved successfully.

The CSV file can be viewed using IntelliJ IDEA, Microsoft Excel or a text editor.

The simulation results are saved automatically when the simulation finishes in the graphical interface. The status shows "Completed - Results Saved" when the data is saved successfully.

During testing, 20 passengers completed the simulation in 127 minutes. The CSV file was created automatically, and the saved values matched the results shown in the application.

## 12. Troubleshooting
| Problem | Possible solution |
|---|---|
| Maven command is not recognized | Use the Maven panel in IntelliJ IDEA. |
| Application does not start | Check the Java SDK and reload Maven dependencies. |
| Invalid simulation settings | Check the input values before starting. |
| Simulation runs slowly | Increase the simulation speed. |
| CSV file is missing | Make sure the simulation has finished successfully and check the results folder. |

## 13. Conclusion

The Airport Simulation application allows users to observe passenger flow, compare waiting and service times, and identify busy service points. The charts, animation and saved results make it easier to understand the performance of the simulated airport.

## 14. Application Screenshots

### 14.1 Simulation Interface

The main interface before starting the simulation.

![Simulation Interface](screenshots/simulation-interface.png)

### 14.2 Completed Simulation

The simulation completed with 20 passengers in 119 minutes.

![Completed Simulation](screenshots/simulation-completed.png)

### 14.3 Simulation Statistics

The statistics and charts show the performance of the airport service points.

![Simulation Statistics](screenshots/simulation-statistics.png)

### 14.4 Airport Animation

The airport layout shows the passenger routes and service points.

![Airport Animation](screenshots/airport-animation.png)

### 14.5 Automatic CSV Saving

The simulation completed with 20 passengers in 127 minutes. The status "Completed - Results Saved" confirms that the results were saved successfully.

![Automatic CSV Saving](screenshots/gui-results-saved.png)

### 14.6 Saved CSV Results

The generated CSV file contains the simulation results and detailed service point statistics. The saved simulation time and completed passenger count match the GUI results.

![Saved CSV Results](screenshots/csv-results.png)