package at.hochschule.burgenland.bswe.algo;

import at.hochschule.burgenland.bswe.algo.io.CsvReader;
import at.hochschule.burgenland.bswe.algo.model.Airport;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import at.hochschule.burgenland.bswe.algo.routing.FlightGraph;
import at.hochschule.burgenland.bswe.algo.routing.RoutePlanner;
import at.hochschule.burgenland.bswe.algo.search.FlightSearch;
import at.hochschule.burgenland.bswe.algo.ui.ConsoleMenu;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        CsvReader reader = new CsvReader();

        List<Airport> airports = reader.readAirportsFromCsv();
        List<Flight> flights = reader.readFlightsFromCsv(airports);
        // routes.csv will be created if it does not already exist
        List<Route> routes = reader.readRoutesFromCsv(flights);

        FlightSearch flightSearch = new FlightSearch(flights);
        RoutePlanner routePlanner = new RoutePlanner(new FlightGraph(flights));

        ConsoleMenu menu = new ConsoleMenu(flightSearch, airports, routePlanner, routes);
        menu.run();
    }
}