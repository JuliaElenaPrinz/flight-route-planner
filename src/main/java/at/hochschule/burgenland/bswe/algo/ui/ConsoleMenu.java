package at.hochschule.burgenland.bswe.algo.ui;

import at.hochschule.burgenland.bswe.algo.comparator.CombinedComparator;
import at.hochschule.burgenland.bswe.algo.comparator.DurationComparator;
import at.hochschule.burgenland.bswe.algo.comparator.PriceComparator;
import at.hochschule.burgenland.bswe.algo.comparator.StopoverComparator;
import at.hochschule.burgenland.bswe.algo.io.CsvWriter;
import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import at.hochschule.burgenland.bswe.algo.routing.RouteCriterion;
import at.hochschule.burgenland.bswe.algo.routing.RoutePlanner;
import at.hochschule.burgenland.bswe.algo.search.FlightSearch;
import at.hochschule.burgenland.bswe.algo.sorting.MergeSort;
import at.hochschule.burgenland.bswe.algo.sorting.QuickSort;

import java.io.UncheckedIOException;
import java.util.*;

public class ConsoleMenu {
    private final FlightSearch flightSearch;
    private final RoutePlanner routePlanner;
    private final List<Route> routes;
    private final CsvWriter csvWriter = new CsvWriter();
    private final Map<String, Airport> airportsByIata = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(FlightSearch flightSearch, List<Airport> airports,
                       RoutePlanner routePlanner, List<Route> routes) {
        this.flightSearch = flightSearch;
        this.routePlanner = routePlanner;
        // eigene Kopie, weil neu berechnete Routen dazukommen
        this.routes = new ArrayList<>(routes);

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
                case "1" -> calculateRoute();
                case "2" -> sortRoutes();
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
            System.out.println();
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

    // Routenberechnung

    private void calculateRoute() {
        Airport origin = readAirport("IATA-Code des Startflughafens: ");
        if (origin == null) {
            return;
        }
        Airport destination = readAirport("IATA-Code des Zielflughafens: ");
        if (destination == null) {
            return;
        }
        if (origin.iata().equals(destination.iata())) {
            System.out.println("Start- und Zielflughafen müssen verschieden sein.");
            return;
        }

        RouteCriterion criterion = readCriterion();
        if (criterion == null) {
            return;
        }

        Route found = routePlanner.findRoute(origin.iata(), destination.iata(), criterion);
        if (found == null) {
            System.out.println("Keine Route von " + origin.iata() + " nach " + destination.iata()
                    + " mit höchstens 3 Umstiegen gefunden.");
            return;
        }

        ConsolePrinter.printRoute(saveRoute(found));
    }

    private RouteCriterion readCriterion() {
        System.out.println("""
            Kriterium:
            1. Günstigste Route
            2. Langsamste Route
            3. Wenigste Umstiege
            """);
        String choice = readInput("Bitte wählen: ");
        if (choice == null) {
            return null;
        }

        switch (choice) {
            case "1":
                return RouteCriterion.CHEAPEST;
            case "2":
                return RouteCriterion.SLOWEST;
            case "3":
                return RouteCriterion.FEWEST_STOPOVERS;
            default:
                System.out.println("Ungültige Auswahl. Bitte 1 bis 3 eingeben.");
                return null;
        }
    }

    // Speichert die Route mit der nächsten freien ID in routes.csv.
    // Ist dieselbe Route (gleiche Flüge) schon gespeichert, wird diese wiederverwendet.
    private Route saveRoute(Route found) {
        List<Flight> flights = found.getFlights();
        int nextId = 1;
        for (Route route : routes) {
            // Flight ist ein Record, equals vergleicht daher die Werte der Flüge
            if (route.getFlights().equals(flights)) {
                System.out.println("Diese Route ist bereits unter ID " + route.getId() + " gespeichert.");
                return route;
            }
            nextId = Math.max(nextId, route.getId() + 1);
        }

        Route route = new Route(nextId, flights);
        routes.add(route);
        try {
            csvWriter.writeRoutesToCsv(routes);
            System.out.println("Route wurde unter ID " + nextId + " gespeichert.");
        } catch (UncheckedIOException e) {
            routes.remove(route);
            System.out.println("Route konnte nicht in routes.csv gespeichert werden.");
        }
        return route;
    }

    // ===== Sortierung =====

    private void sortRoutes() {
        if (routes.isEmpty()) {
            System.out.println("Es sind noch keine Routen gespeichert. Bitte zuerst eine Route berechnen.");
            return;
        }

        List<Route> selected = readRouteIds();
        if (selected == null) {
            return;
        }

        System.out.println("""
                Algorithmus:
                1. Stabil (Merge Sort)
                2. Instabil (Quick Sort)
                """);
        String algorithm = readInput("Bitte wählen: ");
        if (algorithm == null) {
            return;
        }
        if (!algorithm.equals("1") && !algorithm.equals("2")) {
            System.out.println("Ungültige Auswahl. Bitte 1 oder 2 eingeben.");
            return;
        }

        Comparator<Route> comparator = readComparator();
        if (comparator == null) {
            return;
        }

        if (algorithm.equals("1")) {
            MergeSort.sort(selected, comparator);
        } else {
            QuickSort.sort(selected, comparator);
        }

        System.out.println("Sortierte Routen:");
        ConsolePrinter.printRoutes(selected);
    }

    // Liest IDs wie 1,3,5 odeer 1 3 5 jede ID muss existieren.
    private List<Route> readRouteIds() {
        Map<Integer, Route> routesById = new HashMap<>();
        List<Integer> ids = new ArrayList<>();
        for (Route route : routes) {
            routesById.put(route.getId(), route);
            ids.add(route.getId());
        }
        System.out.println("Gespeicherte Routen-IDs: " + ids);

        String input = readRequiredInput("Routen-IDs (z. B. 1,3,5): ");
        if (input == null) {
            return null;
        }

        List<Route> selected = new ArrayList<>();
        // Trennzeichen: Beistrich und/oder Leerzeichen
        for (String part : input.split("[,\\s]+")) {
            if (part.isEmpty()) {
                continue;
            }

            int id;
            try {
                id = Integer.parseInt(part);
            } catch (NumberFormatException e) {
                System.out.println("\"" + part + "\" ist keine gültige Routen-ID.");
                return null;
            }

            Route route = routesById.get(id);
            if (route == null) {
                System.out.println("Es gibt keine Route mit der ID " + id + ".");
                return null;
            }
            selected.add(route);
        }

        if (selected.isEmpty()) {
            System.out.println("Bitte mindestens eine Routen-ID eingeben.");
            return null;
        }
        return selected;
    }

    private Comparator<Route> readComparator() {
        System.out.println("""
                Sortieren nach:
                1. Preis (billigste zuerst)
                2. Flugdauer (schnellste zuerst)
                3. Umstiege (wenigste zuerst)
                4. Kombination (Preis, dann Flugdauer, dann Umstiege)
                """);
        String choice = readInput("Bitte wählen: ");
        if (choice == null) {
            return null;
        }
        switch (choice) {
            case "1":
                return new PriceComparator();
            case "2":
                return new DurationComparator();
            case "3":
                return new StopoverComparator();
            case "4":
                return new CombinedComparator();
            default:
                System.out.println("Ungültige Auswahl. Bitte 1 bis 4 eingeben.");
                return null;
        }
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