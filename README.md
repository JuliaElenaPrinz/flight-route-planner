# Flight Route Planner

A Java-based flight route planning application combining graph traversal, searching, sorting algorithms and CSV data processing.

Originally developed as a collaborative university project for the Algorithms and Programming Techniques course at Hochschule Burgenland (2026).

## Features

- Flight route calculation based on:
  - Lowest price
  - Shortest travel time
  - Longest travel time
  - Fewest stopovers
- Flight search by origin, destination, airline or flight number
- Stable and unstable route sorting
- Custom comparators for price, duration and stopovers
- CSV import and export
- Input validation and error handling
- Interactive console-based user interface
- Persistent storage of calculated routes

## Technologies

- Java 17+
- Maven
- JUnit 5.13.4
- Lombok 1.18.38
- Apache Log4j 2.25.1
- Git

## Prerequisites

- JDK 17 (recommended)
- Apache Maven
- IDE with Lombok annotation processing support

## Algorithms & Data Structures

| Algorithm / Data Structure | Purpose | Time Complexity |
|---|---|---|
| Depth-First Search | Route calculation with backtracking | O(bᵈ) |
| Merge Sort | Stable route sorting | O(n log n) |
| Quick Sort | Unstable route sorting | O(n log n) average |
| HashMap | Graph representation and search indices | O(1) average lookup |
| HashSet | Duplicate detection and airport validation | O(1) average lookup |

### Route Calculation

The flight network is represented as an adjacency list. A recursive depth-first search with backtracking explores possible routes while preventing cycles.

The route calculation considers:

- A maximum of three stopovers
- A minimum connection time of 20 minutes
- Daily recurring flight schedules
- Overnight connections
- Total travel time, including waiting times

Time zones are intentionally excluded according to the original project requirements.

## Project Structure

| Class | Responsibility |
|---|---|
| Airport, Flight | Java Records for airport and flight data |
| Route | Route representation and calculated properties |
| CsvReader | CSV import and validation |
| CsvWriter | Persistent route storage |
| FlightGraph | Graph representation |
| RoutePlanner | Route calculation |
| FlightSearch | HashMap-based flight search |
| MergeSort | Stable sorting |
| QuickSort | Unstable sorting |
| Comparators | Route comparison criteria |
| ConsoleMenu | User interaction |
| ConsolePrinter | Formatted console output |

## My Contributions

**Julia Prinz**

- CSV import and export
- Data validation and error handling
- Airport and Flight data models
- HashMap-based flight search
- Route comparators
- Merge Sort implementation
- Parts of the console interface
- Unit testing

## Team Contributions
S
- Flight graph implementation
- Route calculation using depth-first search and backtracking
- Route data model
- Travel time and connection calculations
- Quick Sort implementation
- Parts of the console interface
- Unit testing

The original Git commit history has been preserved to maintain transparency regarding individual contributions.

## Post-submission Improvements

After completing the university assignment, I independently extended the application to improve data integrity and reliability.

- Detection of duplicate airport IDs
- Detection of duplicate IATA codes
- Detection of duplicate flight IDs
- Detection of duplicate flight numbers
- Validation of negative and non-finite prices
- Referential integrity checks for origin and destination airports
- Additional unit tests for invalid CSV records
- Translation of source code comments into English

Invalid CSV records are logged and skipped without interrupting the remaining import process.

## Getting Started

Clone the repository:

```bash
git clone https://github.com/JuliaElenaPrinz/flight-route-planner.git
```

Navigate to the project directory:

```bash
cd flight-route-planner
```

Build the project:

```bash
mvn clean install
```

Run the `Main` class using your preferred Java IDE.

If required, enable annotation processing for Lombok.

## Testing

The project includes JUnit tests covering CSV processing, flight search, route calculation, comparators and sorting algorithms.

Run all tests:

```bash
mvn clean test
```

## Academic Background

This project was developed as part of the Bachelor's degree programme in Software Engineering and Networked Systems at Hochschule Burgenland.

The primary objective was to apply algorithmic concepts and data structures to a practical software engineering problem.