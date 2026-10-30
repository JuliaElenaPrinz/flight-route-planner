package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.Arrays;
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
    void skipsRoutesWithWrongColumnCountOrBlankFields() throws IOException{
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
