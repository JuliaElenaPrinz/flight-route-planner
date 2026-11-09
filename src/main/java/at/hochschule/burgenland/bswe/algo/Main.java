package at.hochschule.burgenland.bswe.algo;


import at.hochschule.burgenland.bswe.algo.io.CsvReader;
import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.search.FlightSearch;
import at.hochschule.burgenland.bswe.algo.ui.ConsoleMenu;


import java.util.List;

public class Main {

    public static void main(String[] args) {
        CsvReader reader = new CsvReader();

        List<Airport> airports = reader.readAirportsFromCsv();
        List<Flight> flights = reader.readFlightsFromCsv();

        FlightSearch flightSearch = new FlightSearch(flights);
        ConsoleMenu menu = new ConsoleMenu(flightSearch, airports);

        menu.run();

    }


}
