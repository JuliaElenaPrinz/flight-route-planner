package at.hochschule.burgenland.bswe.algo.io;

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

public class CsvWriterTest {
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
    void writeRouteWithTwoFlights() throws IOException {
        Route route = new Route(1, List.of(firstFlight, secondFlight));

        Path path = tempDir.resolve("routes.csv");

        CsvWriter writer = new CsvWriter();
        writer.writeRoutesToCsv(List.of(route), path);

        List<String> lines = Files.readAllLines(path);

        assertEquals(2, lines.size());
        assertEquals("id,flights,totalDuration,totalPrice,stopovers", lines.get(0));
        assertEquals("1,2-3,230,140.00,1", lines.get(1));
    }

    @Test
    void writeRouteOnlyWithHeader() throws IOException {
        Path path = tempDir.resolve("routes.csv");

        CsvWriter writer = new CsvWriter();
        writer.writeRoutesToCsv(List.of(), path);

        List<String> lines = Files.readAllLines(path);

        assertEquals(1, lines.size());
        assertEquals("id,flights,totalDuration,totalPrice,stopovers", lines.get(0));
    }

    @Test
    void writesTwoRoutesWithSeparateFlightIds() throws IOException {
        Route route1 = new Route(1, List.of(firstFlight, secondFlight));

        Flight connectingFlight = new Flight(
                4, "LHR", "JFK", "British Airways", "BA1004",
                480, 400.00, LocalTime.of(12, 0)
        );

        Route route2 = new Route(2, List.of(firstFlight, secondFlight, connectingFlight));

        Path path = tempDir.resolve("routes.csv");

        CsvWriter writer = new CsvWriter();
        writer.writeRoutesToCsv(List.of(route1, route2),path);

        List<String> lines = Files.readAllLines(path);

        assertEquals(3, lines.size());
        assertEquals("1,2-3,230,140.00,1", lines.get(1));
        assertEquals("2,2-3-4,780,540.00,2", lines.get(2));

    }
    @Test
    void overwritesExistingFile () throws IOException{
        Route route = new Route(1, List.of(firstFlight, secondFlight));

        Path path = tempDir.resolve("routes.csv");
        CsvWriter writer = new CsvWriter();

        writer.writeRoutesToCsv(List.of(route),path);
        List<String > lines = Files.readAllLines(path);

        assertEquals(2, lines.size());
        assertEquals("id,flights,totalDuration,totalPrice,stopovers", lines.get(0));
        assertEquals("1,2-3,230,140.00,1", lines.get(1));

        writer.writeRoutesToCsv(List.of(),path);
        lines = Files.readAllLines(path);

        assertEquals(1, lines.size());
        assertEquals("id,flights,totalDuration,totalPrice,stopovers", lines.get(0));
    }
    @Test
    void throwsUncheckedIOExceptionWhenTargetIsDirectory() {
        CsvWriter writer = new CsvWriter();

        try {
            writer.writeRoutesToCsv(List.of(), tempDir);
            fail("Expected an UncheckedIOException");
        } catch (UncheckedIOException e) {
            assertNotNull(e.getCause());
        }
    }

}
