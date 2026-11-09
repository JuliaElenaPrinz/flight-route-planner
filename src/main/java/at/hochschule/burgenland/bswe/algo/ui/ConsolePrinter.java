package at.hochschule.burgenland.bswe.algo.ui;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;

import java.util.List;
import java.util.Locale;

public final class ConsolePrinter {

    private ConsolePrinter() {
    }

    public static void printAirport(Airport airport) {
        System.out.println(String.format(Locale.ROOT,
                "Flughafen: %s - %s, %s (%.5f, %.5f)",
                airport.iata(), airport.city(), airport.country(),
                airport.latitude(), airport.longitude()));
    }

    // Kurzansicht: eine Zeile pro Flug
    public static void printFlights(List<Flight> flights) {
        if (flights.isEmpty()) {
            System.out.println("Keine Flüge gefunden.");
            return;
        }

        System.out.println(flights.size() + " Flug/Flüge gefunden:");
        for (Flight flight : flights) {
            System.out.println("  " + flightLine(flight));
        }
    }

    // Detailansicht (für die Suche nach Flugnummer)
    public static void printFlightDetails(List<Flight> flights) {
        if (flights.isEmpty()) {
            System.out.println("Kein Flug mit dieser Flugnummer gefunden.");
            return;
        }

        for (Flight flight : flights) {
            System.out.println(String.format(Locale.ROOT, """
                    Flug %s (ID %d)
                      Airline: %s
                      Strecke: %s -> %s
                      Abflug:  %s (täglich)
                      Dauer:   %s (%d Minuten)
                      Preis:   %.2f EUR
                    """,
                    flight.flightNumber(), flight.id(), flight.airline(),
                    flight.origin(), flight.destination(),
                    flight.departureTime(),
                    formatDuration(flight.duration()), flight.duration(),
                    flight.price()));
        }
    }

    // Wird auch von deinen Routen-Ausgaben nutzbar sein
    public static String flightLine(Flight flight) {
        return String.format(Locale.ROOT,
                "%-6s %s -> %s  ab %s  %-9s %8.2f EUR  %s",
                flight.flightNumber(), flight.origin(), flight.destination(),
                flight.departureTime(), formatDuration(flight.duration()),
                flight.price(), flight.airline());
    }

    public static String formatDuration(int minutes) {
        return (minutes / 60) + " h " + (minutes % 60) + " min";
    }
}