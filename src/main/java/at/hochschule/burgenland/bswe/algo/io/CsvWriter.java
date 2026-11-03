package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

@Log4j2
public class CsvWriter {
    public static final Path ROUTES_PATH = Paths.get("src", "main", "resources", "routes.csv");

    public void writeRoutesToCsv(List<Route> routes) {
        writeRoutesToCsv(routes, ROUTES_PATH);
    }


    void writeRoutesToCsv(List<Route> routes, Path path) {

        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            //Header
            bw.write("id,flights,totalDuration,totalPrice,stopovers");
            bw.newLine();

            //Liste von Flügen für diese Route, durch Bindestrich (-) getrennt. Z.B.: 1-47-18
            for (Route route : routes) {
                StringJoiner sj = new StringJoiner("-");
                for (Flight flight : route.getFlights()) {
                    sj.add(String.valueOf(flight.id()));
                }
                //Aufbau der Zeile
                String line = route.getId() + ","
                        + sj.toString() + ","
                        + route.getTotalDuration() + ","
                        + String.format(Locale.ROOT, "%.2f", route.getTotalPrice()) + ","
                        + route.getStopovers();

                bw.write(line);
                bw.newLine();
            }


        } catch (IOException e) {
            log.error("Failed to write routes to {}", path, e);
            throw new UncheckedIOException(e);
        }

    }
}
