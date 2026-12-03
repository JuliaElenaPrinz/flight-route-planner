package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CsvReaderTest {

    private Flight firstFlight;
    private Flight secondFlight;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        firstFlight = new Flight(
                2, "VIE", "FRA", "Austrian", "OS1002",
                90, 65.00, LocalTime.of(7, 0)
        );

        secondFlight = new Flight(
                3, "FRA", "LHR", "Lufthansa", "LH1003",
                95, 75.00, LocalTime.of(9, 15)
        );

    }

    private static List<Airport> airports(String... iatas) {
        List<Airport> result = new java.util.ArrayList<>();
        for (int i = 0; i < iatas.length; i++) {
            result.add(new Airport(i + 1, iatas[i], "City", "Country", 0.0, 0.0));
        }
        return result;
    }

    private static final String AIRPORT_HEADER = "id,iata,city,country,latitude,longitude";
    private static final String FLIGHT_HEADER =
            "id,origin,destination,airline,flightNumber,duration,price,departureTime";

    @Test
    void readAirportWithAllFields() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of(
                "id,iata,city,country,latitude,longitude",
                "1,VIE,Vienna,Austria,48.110298,16.5697"
        ));
        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv(path);

        assertEquals(1, airports.size());
        assertEquals(1, airports.get(0).id());
        assertEquals("VIE", airports.get(0).iata());
        assertEquals("Vienna", airports.get(0).city());
        assertEquals("Austria", airports.get(0).country());
        assertEquals(48.110298, airports.get(0).latitude());
        assertEquals(16.5697, airports.get(0).longitude());

    }

    @Test
    void skipsAirportsWithInvalidIata() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of(
                "id,iata,city,country,latitude,longitude",
                "1,vie,Vienna,Austria,48.110298,16.5697",
                "2,VI,Vienna,Austria,48.110298,16.5697",
                "3,VIEX,Vienna,Austria,48.110298,16.5697",
                "4,V1E,Vienna,Austria,48.110298,16.5697",
                "5,VIE,Vienna,Austria,48.110298,16.5697"
        ));
        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv(path);

        assertEquals(1, airports.size());
        assertEquals(5, airports.get(0).id());
        assertEquals("VIE", airports.get(0).iata());
    }

    @Test
    void skipsAirportsWithInvalidNumericFields() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of(
                "id,iata,city,country,latitude,longitude",
                "abc,VIE,Vienna,Austria,48.110298,16.5697",
                "2,VIE,Vienna,Austria,abc,16.5697",
                "3,VIE,Vienna,Austria,48.110298,abc",
                "4,VIE,Vienna,Austria,48.110298,16.5697"
        ));
        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv(path);

        assertEquals(1, airports.size());
        assertEquals(4, airports.get(0).id());

    }

    @Test
    void skipsAirportsWithDuplicateId() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of(
                AIRPORT_HEADER,
                "1,VIE,Vienna,Austria,48.110,16.570",
                "1,FRA,Frankfurt,Germany,50.033,8.570",
                "3,LHR,London,United Kingdom,51.470,-0.459"
        ));
        List<Airport> airports = new CsvReader().readAirportsFromCsv(path);

        assertEquals(2, airports.size());
        assertEquals("VIE", airports.get(0).iata());
        assertEquals("LHR", airports.get(1).iata());
    }

    @Test
    void skipsAirportsWithDuplicateIata() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of(
                AIRPORT_HEADER,
                "1,VIE,Vienna,Austria,48.110,16.570",
                "2,VIE,Wien,Austria,48.110,16.570",
                "3,LHR,London,United Kingdom,51.470,-0.459"
        ));
        List<Airport> airports = new CsvReader().readAirportsFromCsv(path);

        assertEquals(2, airports.size());
        assertEquals(1, airports.get(0).id());
        assertEquals(3, airports.get(1).id());
    }

    @Test
    void throwsUncheckedIOExceptionWhenAirportsFileIsMissing() {
        Path path = tempDir.resolve("airports.csv");

        CsvReader reader = new CsvReader();
        try {
            reader.readAirportsFromCsv(path);
            fail("Expected an UncheckedIOException");
        } catch (UncheckedIOException e) {
            assertNotNull(e.getCause());
        }
    }

    @Test
    void returnsEmptyListWhenAirportsFileIsEmpty() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of());

        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv(path);

        assertTrue(airports.isEmpty());
    }

    @Test
    void returnsEmptyListWhenAirportsFileContainsOnlyHeader() throws IOException {
        Path path = tempDir.resolve("airports.csv");
        Files.write(path, List.of("id,iata,city,country,latitude,longitude"));

        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv(path);

        assertTrue(airports.isEmpty());
    }

    @Test
    void readsFlightWithAllFields() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                "id,origin,destination,airline,flightNumber,duration,price,departureTime",
                "2,VIE,FRA,Austrian,OS1002,90,65.00,07:00"
        ));
        CsvReader reader = new CsvReader();
        List<Flight> flights = reader.readFlightsFromCsv(path, airports("VIE", "FRA"));

        assertEquals(1, flights.size());
        assertEquals(2, flights.get(0).id());
        assertEquals("VIE", flights.get(0).origin());
        assertEquals("FRA", flights.get(0).destination());
        assertEquals("Austrian", flights.get(0).airline());
        assertEquals("OS1002", flights.get(0).flightNumber());
        assertEquals(90, flights.get(0).duration());
        assertEquals(65.00, flights.get(0).price());
        assertEquals(LocalTime.of(7, 0), flights.get(0).departureTime());

    }

    @Test
    void skipsFlightsWithInvalidOriginOrDestination() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                "id,origin,destination,airline,flightNumber,duration,price,departureTime",
                "1,vie,FRA,Austrian,OS1001,90,65.00,07:00",
                "2,VIE,fra,Austrian,OS1002,90,65.00,07:00",
                "3,VIE,FRA,Austrian,OS1003,90,65.00,07:00"
        ));
        CsvReader reader = new CsvReader();
        List<Flight> flights = reader.readFlightsFromCsv(path, airports("VIE", "FRA"));

        assertEquals(1, flights.size());
        assertEquals(3, flights.get(0).id());
        assertEquals("VIE", flights.get(0).origin());
        assertEquals("FRA", flights.get(0).destination());

    }

    @Test
    void skipsFlightsWithInvalidDepartureTime() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                "id,origin,destination,airline,flightNumber,duration,price,departureTime",
                "1,VIE,FRA,Austrian,OS1001,90,65.00,25:00",
                "2,VIE,FRA,Austrian,OS1002,90,65.00,abc",
                "3,VIE,FRA,Austrian,OS1003,90,65.00,07:00"
        ));
        CsvReader reader = new CsvReader();
        List<Flight> flights = reader.readFlightsFromCsv(path, airports("VIE", "FRA"));

        assertEquals(1, flights.size());
        assertEquals(3, flights.get(0).id());
        assertEquals(LocalTime.of(7, 0), flights.get(0).departureTime());

    }

    @Test
    void skipsFlightsWithDuplicateId() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                FLIGHT_HEADER,
                "1,VIE,FRA,Austrian,OS1001,90,65.00,07:00",
                "1,VIE,LHR,Austrian,OS1002,150,220.00,08:00",
                "3,FRA,LHR,Lufthansa,LH1003,95,75.00,09:15"
        ));
        List<Flight> flights = new CsvReader().readFlightsFromCsv(path, airports("VIE", "FRA", "LHR"));

        assertEquals(2, flights.size());
        assertEquals("OS1001", flights.get(0).flightNumber());
        assertEquals("LH1003", flights.get(1).flightNumber());
    }

    @Test
    void skipsFlightsWithDuplicateFlightNumber() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                FLIGHT_HEADER,
                "1,VIE,FRA,Austrian,OS1001,90,65.00,07:00",
                "2,VIE,LHR,Austrian,OS1001,150,220.00,08:00",
                "3,FRA,LHR,Lufthansa,LH1003,95,75.00,09:15"
        ));
        List<Flight> flights = new CsvReader().readFlightsFromCsv(path, airports("VIE", "FRA", "LHR"));

        assertEquals(2, flights.size());
        assertEquals(1, flights.get(0).id());
        assertEquals(3, flights.get(1).id());
    }

    @Test
    void skipsFlightsWithNegativeOrNonFinitePrice() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                FLIGHT_HEADER,
                "1,VIE,FRA,Austrian,OS1001,90,-65.00,07:00",
                "2,VIE,FRA,Austrian,OS1002,90,NaN,07:00",
                "3,VIE,FRA,Austrian,OS1003,90,0.00,07:00",
                "4,VIE,FRA,Austrian,OS1004,90,65.00,07:00"
        ));
        List<Flight> flights = new CsvReader().readFlightsFromCsv(path, airports("VIE", "FRA"));

        assertEquals(2, flights.size());
        assertEquals(3, flights.get(0).id());
        assertEquals(4, flights.get(1).id());
    }

    @Test
    void skipsFlightsWithUnknownOriginOrDestinationAirport() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                FLIGHT_HEADER,
                "1,XXX,FRA,Austrian,OS1001,90,65.00,07:00",
                "2,VIE,YYY,Austrian,OS1002,90,65.00,07:00",
                "3,VIE,FRA,Austrian,OS1003,90,65.00,07:00"
        ));
        List<Flight> flights = new CsvReader().readFlightsFromCsv(path, airports("VIE", "FRA"));

        assertEquals(1, flights.size());
        assertEquals(3, flights.get(0).id());
    }

    @Test
    void skipsAllFlightsWhenNoAirportsAreKnown() throws IOException {
        Path path = tempDir.resolve("flights.csv");
        Files.write(path, List.of(
                FLIGHT_HEADER,
                "1,VIE,FRA,Austrian,OS1001,90,65.00,07:00"
        ));
        List<Flight> flights = new CsvReader().readFlightsFromCsv(path, List.of());

        assertTrue(flights.isEmpty());
    }


    @Test
    void createsMissingRoutesFile() throws IOException {
        Path path = tempDir.resolve("routes.csv");
        CsvReader reader = new CsvReader();

        List<Route> routes = reader.readRoutesFromCsv(List.of(), path);
        assertTrue(routes.isEmpty());

        List<String> lines = Files.readAllLines(path);
        assertEquals(1, lines.size());
        assertEquals("id,flights,totalDuration,totalPrice,stopovers", lines.get(0));
    }

    @Test
    void readRouteWithTwoFlights() throws IOException {

        Path path = tempDir.resolve("routes.csv");

        Files.write(path, List.of(
                "id,flights,totalDuration,totalPrice,stopovers",
                "1,2-3,230,140.0,1"
        ));
        CsvReader reader = new CsvReader();
        List<Route> routes = reader.readRoutesFromCsv(List.of(firstFlight, secondFlight), path);

        assertEquals(1, routes.size());
        assertEquals(1, routes.get(0).getId());
        assertEquals(List.of(firstFlight, secondFlight), routes.get(0).getFlights());
    }

    @Test
    void skipRouteWithUnknownFlightId() throws IOException {

        Path path = tempDir.resolve("routes.csv");

        Files.write(path, List.of(
                "id,flights,totalDuration,totalPrice,stopovers",
                "1,2-999,230,140.0,1",
                "2,2-3,230,140.0,1"
        ));
        CsvReader reader = new CsvReader();
        List<Route> routes = reader.readRoutesFromCsv(List.of(firstFlight, secondFlight), path);

        assertEquals(1, routes.size());
        assertEquals(2, routes.get(0).getId());
        assertEquals(List.of(firstFlight, secondFlight), routes.get(0).getFlights());

    }

    @Test
    void skipRouteWithInvalidFlightId() throws IOException {
        Path path = tempDir.resolve("routes.csv");

        Files.write(path, List.of(
                "id,flights,totalDuration,totalPrice,stopovers",
                "1,2-abc,230,140.0,1",
                "2,2-3,230,140.0,1"
        ));
        CsvReader reader = new CsvReader();
        List<Route> routes = reader.readRoutesFromCsv(List.of(firstFlight, secondFlight), path);

        assertEquals(1, routes.size());
        assertEquals(2, routes.get(0).getId());
        assertEquals(List.of(firstFlight, secondFlight), routes.get(0).getFlights());

    }

    @Test
    void skipsRoutesWithInvalidNumericFields() throws IOException {
        Path path = tempDir.resolve("routes.csv");

        Files.write(path, List.of(
                "id,flights,totalDuration,totalPrice,stopovers",
                "1,2-3,abc,140.0,1",
                "2,2-3,230,abc,1",
                "3,2-3,230,140.0,abc",
                "4,2-3,230,140.0,1"
        ));
        CsvReader reader = new CsvReader();
        List<Route> routes = reader.readRoutesFromCsv(List.of(firstFlight, secondFlight), path);

        assertEquals(1, routes.size());
        assertEquals(4, routes.get(0).getId());
        assertEquals(List.of(firstFlight, secondFlight), routes.get(0).getFlights());
    }

    @Test
    void skipsRoutesWithWrongColumnCountOrBlankFields() throws IOException {
        Path path = tempDir.resolve("routes.csv");

        Files.write(path, List.of(
                "id,flights,totalDuration,totalPrice,stopovers",
                "1,2-3,230,140.0",
                "2,,230,140.0,1",
                "3,2-3,230,140.0,1"
        ));
        CsvReader reader = new CsvReader();
        List<Route> routes = reader.readRoutesFromCsv(List.of(firstFlight, secondFlight), path);

        assertEquals(1, routes.size());
        assertEquals(3, routes.get(0).getId());
        assertEquals(List.of(firstFlight, secondFlight), routes.get(0).getFlights());

    }


}
