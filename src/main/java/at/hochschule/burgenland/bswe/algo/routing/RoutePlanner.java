package at.hochschule.burgenland.bswe.algo.routing;

import at.hochschule.burgenland.bswe.algo.comparator.CombinedComparator;
import at.hochschule.burgenland.bswe.algo.comparator.DurationComparator;
import at.hochschule.burgenland.bswe.algo.comparator.PriceComparator;
import at.hochschule.burgenland.bswe.algo.comparator.StopoverComparator;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;

import java.util.*;

public class RoutePlanner {

    // max. 4 flights = max. 3 stopovers
    private static final int MAX_FLIGHTS = 4;

    private final FlightGraph graph;

    public RoutePlanner(FlightGraph graph) {
        this.graph = graph;
    }

    public Route findRoute(String origin, String destination, RouteCriterion criterion) {
        Comparator<Route> comparator = comparatorFor(criterion).thenComparing(new CombinedComparator());

        Route bestRoute = null;
        for (Route route : findAllRoutes(origin, destination)) {
            if (bestRoute == null || comparator.compare(route, bestRoute) < 0) {
                bestRoute = route;
            }
        }
        return bestRoute;
    }

    public List<Route> findAllRoutes(String origin, String destination) {
        List<Route> foundRoutes = new ArrayList<>();
        Set<String> visitedAirports = new HashSet<>();
        visitedAirports.add(origin);

        searchRoutes(origin, destination, new ArrayList<>(), visitedAirports, foundRoutes);
        return foundRoutes;
    }

    // Recursive depth-first search with backtracking
    private void searchRoutes(String currentAirport, String destination, List<Flight> currentFlights,
                              Set<String> visitedAirports, List<Route> foundRoutes) {
        for (Flight flight : graph.getOutgoingFlights(currentAirport)) {
            String nextAirport = flight.destination();

            // keinen Flughafen zweimal besuchen
            if (visitedAirports.contains(nextAirport)) {
                continue;
            }

            currentFlights.add(flight);

            if (nextAirport.equals(destination)) {
                foundRoutes.add(new Route(foundRoutes.size() + 1, currentFlights));
            } else if (currentFlights.size() < MAX_FLIGHTS) {
                visitedAirports.add(nextAirport);
                searchRoutes(nextAirport, destination, currentFlights, visitedAirports, foundRoutes);
                visitedAirports.remove(nextAirport);
            }

            // Backtracking: Remove the last flight again
            currentFlights.remove(currentFlights.size() - 1);
        }
    }

    private Comparator<Route> comparatorFor(RouteCriterion criterion) {
        return switch (criterion) {
            case CHEAPEST -> new PriceComparator();
            case FASTEST -> new DurationComparator();
            case SLOWEST -> new DurationComparator().reversed();
            case FEWEST_STOPOVERS -> new StopoverComparator();
        };
    }
}
