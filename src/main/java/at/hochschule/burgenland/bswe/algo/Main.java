package at.hochschule.burgenland.bswe.algo;


import at.hochschule.burgenland.bswe.algo.io.CsvReader;
import at.hochschule.burgenland.bswe.algo.model.Airport;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv();

        for (Airport airport: airports){
            System.out.println(airport);
        }
    }




}
