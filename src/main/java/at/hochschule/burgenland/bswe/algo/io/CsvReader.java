package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Log4j2
public class CsvReader {

    public List<Airport> readAirportsFromCsv() {
        Path path = Paths.get("src", "main", "resources", "airports.csv");

        return readCsv(path, 6, fields -> {
            if (!isValidIata(fields[1])) {
                throw new IllegalArgumentException(
                        "invalid IATA format; expected 3 uppercase letters (A-Z)"
                );
            }

            return new Airport(
                    Integer.parseInt(fields[0]),    //id
                    fields[1],                      //iata
                    fields[2],                      // city
                    fields[3],                      //country
                    Double.parseDouble(fields[4]),  //latitude
                    Double.parseDouble(fields[5])   //longitude
            );
        });
    }

    public List<Flight> readFlightsFromCsv() {
        Path path = Paths.get("src", "main", "resources", "flights.csv");

        return readCsv(path, 8, fields -> {
            if (!isValidIata(fields[1]) || !isValidIata(fields[2])) {
                throw new IllegalArgumentException(
                        "invalid origin or destination IATA format"
                );
            }

            return new Flight(
                    Integer.parseInt(fields[0]),        //id
                    fields[1],                          //origin
                    fields[2],                          //destination
                    fields[3],                          //airline
                    fields[4],                          //flightNumber
                    Integer.parseInt(fields[5]),        //duration
                    Double.parseDouble(fields[6]),      //price
                    LocalTime.parse(fields[7])          //departureTime
            );
        });
    }

    private <T> List<T> readCsv(Path path, int expectedColumns, Function<String[], T> mapper) {
        List<T> result = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // Header überspringen

            String line;
            int lineNr = 1;

            while ((line = br.readLine()) != null) {
                lineNr++;

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (!hasExpectedColumnCount(fields, expectedColumns)) {
                    log.warn("Skipping row {}: expected {} columns, found {}. Content: {}",
                            lineNr, expectedColumns, fields.length, line
                    );
                    continue;
                }

                for (int i = 0; i < fields.length; i++) {
                    fields[i] = fields[i].trim();
                }

                if (hasBlankField(fields)) {
                    log.warn("Skipping row {}: a required field is blank. Content: {}",
                            lineNr, line
                    );
                    continue;
                }

                try {
                    result.add(mapper.apply(fields));
                } catch (IllegalArgumentException | DateTimeParseException e) {
                    log.warn(
                            "Skipping row {}: {}. Content: {}",
                            lineNr, e.getMessage(), line
                    );
                }
            }

        } catch (IOException e) {
            log.error("Failed to read CSV data from {}", path, e);
            throw new UncheckedIOException(e);
        }

        return result;
    }

    private boolean hasBlankField(String[] fields) {
        for (String field : fields) {
            if (field.isBlank()) {
                return true;
            }
        }
        return false;
    }

    private static boolean isValidIata(String iata) {
        return iata.trim().matches("[A-Z]{3}");
    }

    private boolean hasExpectedColumnCount(String[] fields, int expected) {
        return fields.length == expected;
    }
}






