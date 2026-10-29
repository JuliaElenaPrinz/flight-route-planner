package at.hochschule.burgenland.bswe.algo;


import at.hochschule.burgenland.bswe.algo.io.CsvReader;
import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;


import java.util.List;

public class Main {

    public static void main(String[] args) {
        CsvReader reader = new CsvReader();
        List<Airport> airports = reader.readAirportsFromCsv();

      /*  for (Airport airport: airports){
            System.out.println(airport);
        }

       */
        List<Flight> flights = reader.readFlightsFromCsv();
        for (Flight flight: flights){
            System.out.println(flight);
        }


    }




}
