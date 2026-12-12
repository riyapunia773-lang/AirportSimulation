# Airport Simulation - Project Documentation

## 1. Project Overview

Airport Simulation is a Java project that simulates passenger flow through an airport. The application uses JavaFX for the graphical user interface.

Users can change simulation settings, observe passenger movement and view statistics to understand the performance of different airport service points.

## 2. Project Objectives

- Apply object-oriented programming concepts.
- Simulate passenger movement through an airport.
- Understand waiting times and service times.
- Compare the performance of different service points.
- Save simulation results in a CSV file.
- Test and document the application.

## 3. Main Features

- Configurable number of passengers and baggage probability.
- Configurable arrival and service time distributions.
- Four airport service points.
- Start, Stop and Reset controls.
- Simulation speed control from 0.5x to 5.0x.
- Live passenger statistics.
- Service point utilization and average passenger time charts.
- Airport passenger animation.
- Detailed CSV result storage through the console version.

## 4. Documentation Files

| File | Description | Status |
|---|---|---|
| UserManual.md | Instructions for using the application | Updated |
| README.md | Project documentation overview | Updated |
| TestingReport.md | Test cases and testing results | To be confirmed |
| Java source files | Javadoc documentation | Added |

The user manual is available in the `docs` folder.

## 5. Data Storage

The `CSVStorage.java` class was created to save basic simulation data, including simulation time and the number of completed passengers.

Append mode is used to keep previous results. The CSV header is written only when the file is empty.

The project also includes a `SimulationResults.java` class for storing detailed simulation results.

Running `Main.java` saves detailed results in:

`results/simulation_results.csv`

The detailed CSV file contains information about:

- Result ID
- Simulation time
- Completed passengers
- Service point names
- Passengers served
- Total waiting time
- Total service time
- Busy time
- Average waiting time

Automatic CSV saving has been tested successfully in both the console version and the graphical interface. The results are saved in the results/simulation_results.csv file when the simulation finishes successfully.

## 6. Basic Testing

The `CSVStorageTest.java` class was used to test the basic CSV storage feature with sample data.

| Test | Result |
|---|---|
| CSV file creation | Passed |
| Saving sample data | Passed |
| Preserving previous results | Passed |
| Avoiding duplicate headers | Passed |

## 7. Application Testing

The graphical application was tested with 20 passengers and a baggage probability of 0.5.

The simulation was completed successfully at 5.0x speed.

| Measurement | Result |
|---|---|
| Completed passengers | 20 |
| Simulation time | 119 minutes |
| Average waiting time | 33.15 minutes |
| Average service time | 10.95 minutes |
| Throughput | 10.08 passengers/hour |

The charts showed that the security check had the highest utilization during this run.

A separate test was performed by running `Main.java`. In that run, 20 passengers completed the simulation in 121 minutes, and the detailed CSV file was created successfully.

### Automatic CSV Saving Test

An additional GUI test was performed after integrating automatic CSV result saving.

| Measurement | Result |
|---|---|
| Completed passengers | 20 |
| Simulation time | 127 minutes |
| Average waiting time | 36.70 minutes |
| Average service time | 11.30 minutes |
| Throughput | 9.45 passengers/hour |
| Automatic CSV saving | Successful |

The application displayed "Completed - Results Saved". The CSV file was created automatically, and the saved values matched the simulation results.

These results are examples from actual test runs. Results may change between simulations.

## 8. Group Members and Responsibilities

- **Riya:** Backend and Simulation Logic
- **Khusbu:** JavaFX GUI
- **Anik:** Statistics and Visualization
- **Farha:** Basic CSV Storage, Basic Testing, User Manual and Project Documentation
- **Khalid:** Results Integration, Detailed Testing and Javadoc

## 9. Documentation Maintenance

Project documentation is organized in the `docs` folder.

The documentation should be updated whenever new features are added or existing features are changed. The user manual, testing results and documentation should be reviewed before the final project submission.