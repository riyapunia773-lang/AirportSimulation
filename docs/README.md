# Airport Simulation - Project Documentation

## 1. Project Overview

Airport Simulation is a Java-based project that simulates passenger movement and service activities at an airport. The project uses JavaFX for the graphical user interface.

## 2. Project Objectives

- Understand object-oriented programming.
- Simulate airport passenger flow.
- Analyze airport service performance.
- Store simulation results in a CSV file.
- Test and document the application.

## 3. Documentation Files

| File | Description | Status |
|---|---|---|
| UserManual.md | Instructions for using the application | Draft completed |
| README.md | Project documentation overview | Available |
| TestingReport.md | Test cases and testing results | Planned |
| javadoc/ | Java class and method documentation | Planned |

## 4. Data Storage

The CSVStorage.java class is responsible for saving simulation data in a CSV file.

The current CSV storage feature saves:

- Simulation time
- Completed passengers

Append mode is used to keep previous results when new data is saved.

Automatic result saving and detailed statistics storage are under development.

## 5. Basic Testing

The CSVStorageTest.java class was used to test the CSV storage feature with sample data.

| Test | Result |
|---|---|
| CSV file creation | Passed |
| Saving data | Passed |
| Preserving previous results | Passed |
| Avoiding duplicate headers | Passed |

## 6. Group Members and Responsibilities

- Riya: Backend and Simulation Logic
- Khusbu: JavaFX GUI
- Anik: Statistics and Visualization
- Farha: Data Storage and Documentation
- Khalid: Results Integration, Testing and Javadoc

## 7. Documentation Maintenance

All project documentation should be kept in the docs folder. The documentation should be updated when new features are added or existing features are changed.

The user manual and testing documentation should be reviewed before the final project submission.