package at.hochschule.burgenland.bswe.algo.ui;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.search.FlightSearch;

import java.util.*;

public class ConsoleMenu {
    private final FlightSearch flightSearch;
    private final Map<String, Airport> airportsByIata = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(FlightSearch flightSearch, List<Airport> airports) {
        this.flightSearch = flightSearch;

        for (Airport airport : airports) {
            airportsByIata.put(airport.iata(), airport);
        }
    }

    public void run() {
        while (true) {
            System.out.println("""
                    === Flugroutenplaner ===
                    1. Routenberechnung
                    2. Sortierung
                    3. Suche
                    0. Beenden
                    """);

            String choice = readInput("Bitte wählen: ");
            if (choice == null) {
                return;
            }

            switch (choice) {
                // TODO: noch zu ergänzen
                //case "1" ->
                //case "2" ->
                case "3" -> showSearchMenu();
                case "0" -> {
                    System.out.println("Programm beendet.");
                    return;
                }
                default -> System.out.println(
                        "Ungültige Auswahl. Bitte 0 bis 3 eingeben."
                );
            }
        }
    }

    private void showSearchMenu() {
        while (true) {
            System.out.println("""                    
                    === Flugsuche ===
                    1. Nach Startflughafen
                    2. Nach Zielflughafen
                    3. Nach Airline
                    4. Nach Flugnummer
                    0. Zurück zum Hauptmenü
                    """);

            String choice = readInput("Bitte wählen: ");
            if (choice == null) {
                return;
            }

            switch (choice) {
                case "1" -> searchByOrigin();
                case "2" -> searchByDestination();
                case "3" -> searchByAirline();
                case "4" -> searchByFlightNumber();
                case "0" -> {
                    return;
                }
                default -> System.out.println(
                        "Ungültige Auswahl. Bitte 0 bis 4 eingeben."
                );
            }
        }
    }

    private void searchByOrigin() {
        Airport airport = readAirport("IATA-Code des Startflughafens: ");
        if (airport == null) {
            return;
        }

        ConsolePrinter.printAirport(airport);
        ConsolePrinter.printFlights(
                flightSearch.findByOrigin(airport.iata())
        );
    }

    private void searchByDestination() {
        Airport airport = readAirport("IATA-Code des Zielflughafens: ");
        if (airport == null) {
            return;
        }

        ConsolePrinter.printAirport(airport);
        ConsolePrinter.printFlights(
                flightSearch.findByDestination(airport.iata())
        );
    }

    private void searchByAirline() {
        String airline = readRequiredInput("Name der Airline (z. B. Austrian): ");
        if (airline == null) {
            return;
        }

        ConsolePrinter.printFlights(
                flightSearch.findByAirline(airline)
        );
    }

    private void searchByFlightNumber() {
        String flightNumber = readRequiredInput("Flugnummer: ");
        if (flightNumber == null) {
            return;
        }

        flightNumber = flightNumber.toUpperCase(Locale.ROOT);

        ConsolePrinter.printFlightDetails(
                flightSearch.findByFlightNumber(flightNumber)
        );
    }

    // Gemeinsame Prüfung für Start- und Zielflughafen.
    private Airport readAirport(String prompt) {
        String iata = readRequiredInput(prompt);
        if (iata == null) {
            return null;
        }

        iata = iata.toUpperCase(Locale.ROOT);

        if (!iata.matches("[A-Z]{3}")) {
            System.out.println(
                    "Bitte genau drei Buchstaben von A bis Z eingeben."
            );
            return null;
        }

        Airport airport = airportsByIata.get(iata);

        if (airport == null) {
            System.out.println(
                    "Kein Flughafen mit dem IATA-Code " + iata + " gefunden."
            );
        }

        return airport;
    }

    // Verhindert leere Sucheingaben.
    private String readRequiredInput(String prompt) {
        String input = readInput(prompt);
        if (input == null) {
            return null;
        }

        if (input.isBlank()) {
            System.out.println("Die Eingabe darf nicht leer sein.");
            return null;
        }

        return input;
    }

    // Liest eine Zeile; bei beendetem Eingabestrom wird null geliefert.
    private String readInput(String prompt) {
        System.out.print(prompt);

        if (!scanner.hasNextLine()) {
            return null;
        }

        return scanner.nextLine().trim();
    }
}


