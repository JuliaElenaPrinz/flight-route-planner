package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.function.Function;

@Log4j2
public class CsvReader {

    private static final Path AIRPORTS_PATH = Paths.get("src", "main", "resources", "airports.csv");
    private static final Path FLIGHTS_PATH = Paths.get("src", "main", "resources", "flights.csv");

    public List<Airport> readAirportsFromCsv() {
        return readAirportsFromCsv(AIRPORTS_PATH);
    }

    List<Airport> readAirportsFromCsv(Path path) {
        Set<Integer> airportIds = new HashSet<>();
        Set<String> airportIatas = new HashSet<>();

        return readCsv(path, 6, fields -> {
            if (!isValidIata(fields[1])) {
                throw new IllegalArgumentException(
                        "invalid IATA format; expected 3 uppercase letters (A-Z)"
                );
            }
            int id = Integer.parseInt(fields[0]);
            String iata = fields[1];

            if (airportIds.contains(id)) {
                throw new IllegalArgumentException(
                        "Duplicate airport ID: " + id
                );
            }
            if (airportIatas.contains(iata)) {
                throw new IllegalArgumentException(
                        "Duplicate airport IATA: " + iata
                );
            }
            Airport airport = new Airport(
                    id,                                 //id
                    iata,                               //iata
                    fields[2],                          //city
                    fields[3],                          //country
                    Double.parseDouble(fields[4]),      //latitude
                    Double.parseDouble(fields[5])       //longitude
            );

            airportIds.add(id);
            airportIatas.add(iata);
            return airport;
        });
    }

    public List<Flight> readFlightsFromCsv(List<Airport> airports) {
        return readFlightsFromCsv(FLIGHTS_PATH, airports);
    }

    List<Flight> readFlightsFromCsv(Path path, List<Airport> airports) {
        Set<Integer> flightIds = new HashSet<>();
        Set<String> flightNumbers = new HashSet<>();
        Set<String> knownIatas = new HashSet<>();

        for (Airport airport : airports) {
            knownIatas.add(airport.iata());
        }

        return readCsv(path, 8, fields -> {
            if (!isValidIata(fields[1]) || !isValidIata(fields[2])) {
                throw new IllegalArgumentException(
                        "invalid origin or destination IATA format; expected 3 uppercase letters (A-Z)"
                );
            }

            if (!knownIatas.contains(fields[1])) {
                throw new IllegalArgumentException(
                        "Unknown origin airport: " + fields[1]
                );
            }
            if (!knownIatas.contains(fields[2])) {
                throw new IllegalArgumentException(
                        "Unknown destination airport: " + fields[2]
                );
            }

            int id = Integer.parseInt(fields[0]);
            String flightNumber = fields[4];
            double price = Double.parseDouble(fields[6]);


            if (flightIds.contains(id)) {
                throw new IllegalArgumentException(
                        "Duplicate flight ID: " + id
                );
            }

            if (flightNumbers.contains(flightNumber)) {
                throw new IllegalArgumentException(
                        "Duplicate flight number: " + flightNumber
                );
            }

            if (price < 0 || !Double.isFinite(price)) {
                throw new IllegalArgumentException(
                        "Invalid flight price: " + price
                );
            }

            Flight flight = new Flight(
                    id,        //id
                    fields[1],                          //origin
                    fields[2],                          //destination
                    fields[3],                          //airline
                    flightNumber,                       //flightNumber
                    Integer.parseInt(fields[5]),        //duration
                    price,                              //price
                    LocalTime.parse(fields[7])          //departureTime
            );

            flightIds.add(id);
            flightNumbers.add(flightNumber);
            return flight;
        });
    }

    public List<Route> readRoutesFromCsv(List<Flight> flights) {
        return readRoutesFromCsv(flights, CsvWriter.ROUTES_PATH);
    }

    List<Route> readRoutesFromCsv(List<Flight> flights, Path path) {

        if (!Files.exists(path)) {
            CsvWriter writer = new CsvWriter();
            writer.writeRoutesToCsv(List.of(), path);
            return new ArrayList<>();
        }

        Map<Integer, Flight> flightsById = new HashMap<>();
        for (Flight flight : flights) {

            flightsById.put(flight.id(), flight);
        }

        return readCsv(path, 5, fields -> {
            // Check the number format; the route calculates the total figures itself based on the flights.
            Integer.parseInt((fields[2]));
            Double.parseDouble(fields[3]);
            Integer.parseInt(fields[4]);

            List<Flight> routeFlights = new ArrayList<>();

            String[] flightIds = fields[1].split("-", -1); // "1-3-4" → "1", "3", "4"
            for (int i = 0; i < flightIds.length; i++) {
                int id = Integer.parseInt(flightIds[i]);

                Flight flight = flightsById.get(id);

                if (flight == null) {
                    throw new IllegalArgumentException("Unknown flight Id: " + id);
                }

                routeFlights.add(flight);

            }

            return new Route(
                    Integer.parseInt(fields[0]),    //id
                    routeFlights                    //List of flights
            );
        });


    }

    private <T> List<T> readCsv(Path path, int expectedColumns, Function<String[], T> mapper) {
        List<T> result = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // Skip header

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






