# Airport Simulation - User Manual

## 1. Introduction

Airport Simulation is a Java application that simulates passenger movement and different services at an airport. The main purpose of this application is to understand passenger flow, waiting times and airport service performance.

## 2. System Requirements

- Java JDK 21
- IntelliJ IDEA
- Maven
- JavaFX

## 3. How to Open the Project

1. Download or clone the AirportSimulation project from GitHub.
2. Open the project in IntelliJ IDEA.
3. Load the Maven dependencies.
4. Make sure the correct Java version is selected.

## 4. How to Start the Application

Open the terminal in the project folder and enter:

`mvn javafx:run`

The airport simulation window should open.

## 5. Airport Service Points

The airport simulation has four service points:

- Self Check-in Kiosk
- Check-in Counter
- Baggage Drop
- Security Check

Passengers follow different routes depending on their requirements.

## 6. Simulation Settings

Before starting the simulation, users can configure the available simulation parameters, such as:

- Number of passengers
- Passenger arrival times
- Service time distributions
- Baggage probability

## 7. Simulation Controls

- Start: Starts the simulation.
- Stop: Stops the running simulation.
- Reset: Resets the simulation.
- Speed control: Changes the simulation speed.

## 8. Simulation Results

The simulator is designed to provide information about passenger processing, waiting time, service time, throughput and service point utilization.

## 9. CSV Data Storage

The CSV storage feature saves simulation time and the number of completed passengers in a file named `simulation_results.csv`.

Previous results are preserved when new results are added.

The basic CSV storage feature has been tested successfully using sample data.

Example:

| Simulation Time | Completed Passengers |
|---|---|
| 120.5 | 100 |
| 150.0 | 80 |

The CSV file can be opened using Microsoft Excel or a text editor.

Automatic saving of actual simulation results and detailed statistics is currently under development.

## 10. Troubleshooting

- Make sure Java and Maven are configured correctly.
- Reload Maven dependencies if the application does not start.
- Enter valid values in the simulation input fields.
- Check the application console if an error occurs.
- Make sure the application has permission to create and write files.

## 11. Conclusion

The Airport Simulation helps users understand airport passenger flow and service performance through a graphical simulation interface.

Note: This user manual is a draft and will be updated after the final simulation features are completed.