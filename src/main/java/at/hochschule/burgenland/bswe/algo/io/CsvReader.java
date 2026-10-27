package at.hochschule.burgenland.bswe.algo.io;

import at.hochschule.burgenland.bswe.algo.model.Airport;
import lombok.extern.log4j.Log4j2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Log4j2
public class CsvReader {

    public List<Airport> readAirportsFromCsv() {
        Path path = Paths.get("src", "main", "resources", "airports.csv");
        List<Airport> airports = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine();
            String line;
            int lineNr = 1;

            while ((line = br.readLine()) != null) {
                lineNr++;

                if (line.isBlank()) continue;

                String[] split = line.split(",", -1);
                if (split.length != 6) {
                    log.warn("Skipping row {}: expected 6 columns, found {}. Content: {}", lineNr, split.length, line);
                    continue;
                }
                if (hasBlankField(split)) {
                    log.warn("Skipping row {}: a required field is blank. Content: {}", lineNr, line);
                    continue;
                }
                if (!split[1].trim().matches("[A-Z]{3}")){
                    log.warn("Skipping row {}: invalid IATA format; expected 3 uppercase letters (A-Z). Content: {}", lineNr, line);
                    continue;
                }

                try {
                    airports.add(new Airport(
                            Integer.parseInt(split[0].trim()),     //id
                            split[1].trim(),                       //iata
                            split[2].trim(),                       //city
                            split[3].trim(),                       //country
                            Double.parseDouble(split[4].trim()),   //latitude
                            Double.parseDouble(split[5].trim())    //longitude
                    ));
                } catch (NumberFormatException e) {
                    log.warn("Skipping row {}: invalid numeric value. Content: {}", lineNr, line);
                }
            }

        } catch (IOException e) {
            log.error("Failed to read airport data from {}", path, e);
            throw new UncheckedIOException(e);
        }
        return airports;
    }

    private boolean hasBlankField(String[] fields){
        for (String field: fields){
            if(field.isBlank()){
                return true;
            }
        }
        return false;
    }
}
