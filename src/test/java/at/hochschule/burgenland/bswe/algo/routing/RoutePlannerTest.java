package at.hochschule.burgenland.bswe.algo.routing;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoutePlannerTest {

    private Flight createFlight(int id, String origin, String destination, int duration, double price, String departureTime) {
        return new Flight(id, origin, destination, "Austrian", "OS" + id, duration, price, LocalTime.parse(departureTime));
    }

    // drei Wege von VIE nach LHR:
    // direkt:          150 min, 300 €, 0 Umstiege
    // über FRA:        230 min, 140 €, 1 Umstieg
    // über MUC und AMS: 300 min, 120 €, 2 Umstiege
    private RoutePlanner createPlanner() {
        List<Flight> flights = List.of(
                createFlight(1, "VIE", "LHR", 150, 300.00, "08:00"),
                createFlight(2, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(3, "FRA", "LHR", 95, 75.00, "09:15"),
                createFlight(4, "VIE", "MUC", 60, 50.00, "06:00"),
                createFlight(5, "MUC", "AMS", 80, 40.00, "07:30"),
                createFlight(6, "AMS", "LHR", 60, 30.00, "10:00")
        );
        return new RoutePlanner(new FlightGraph(flights));
    }

    @Test
    void findAllRoutesFindsEveryPath() {
        List<Route> routes = createPlanner().findAllRoutes("VIE", "LHR");

        assertEquals(3, routes.size());
    }

    @Test
    void cheapestRoute() {
        Route route = createPlanner().findRoute("VIE", "LHR", RouteCriterion.CHEAPEST);

        assertEquals(120.00, route.getTotalPrice(), 0.001);
        assertEquals(2, route.getStopovers());
    }

    @Test
    void fastestRoute() {
        Route route = createPlanner().findRoute("VIE", "LHR", RouteCriterion.FASTEST);

        assertEquals(150, route.getTotalDuration());
    }

    @Test
    void slowestRoute() {
        Route route = createPlanner().findRoute("VIE", "LHR", RouteCriterion.SLOWEST);

        assertEquals(300, route.getTotalDuration());
    }

    @Test
    void fewestStopoversRoute() {
        Route route = createPlanner().findRoute("VIE", "LHR", RouteCriterion.FEWEST_STOPOVERS);

        assertEquals(0, route.getStopovers());
    }

    @Test
    void noRouteReturnsNull() {
        RoutePlanner planner = createPlanner();

        // von LHR geht kein Flug weg
        assertNull(planner.findRoute("LHR", "VIE", RouteCriterion.CHEAPEST));
        assertTrue(planner.findAllRoutes("LHR", "VIE").isEmpty());
    }

    @Test
    void unknownAirportReturnsNull() {
        assertNull(createPlanner().findRoute("XXX", "LHR", RouteCriterion.FASTEST));
    }

    @Test
    void routeWithMoreThanFourFlightsIsNotFound() {
        RoutePlanner planner = new RoutePlanner(new FlightGraph(List.of(
                createFlight(1, "AAA", "BBB", 60, 10.00, "06:00"),
                createFlight(2, "BBB", "CCC", 60, 10.00, "08:00"),
                createFlight(3, "CCC", "DDD", 60, 10.00, "10:00"),
                createFlight(4, "DDD", "EEE", 60, 10.00, "12:00"),
                createFlight(5, "EEE", "FFF", 60, 10.00, "14:00")
        )));

        // 4 Flüge sind erlaubt, 5 nicht mehr
        assertEquals(1, planner.findAllRoutes("AAA", "EEE").size());
        assertTrue(planner.findAllRoutes("AAA", "FFF").isEmpty());
    }

    @Test
    void airportIsNotVisitedTwice() {
        // Kreis VIE -> FRA -> VIE darf nicht genommen werden
        RoutePlanner planner = new RoutePlanner(new FlightGraph(List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(2, "FRA", "VIE", 90, 65.00, "10:00"),
                createFlight(3, "FRA", "LHR", 95, 75.00, "09:15")
        )));

        List<Route> routes = planner.findAllRoutes("VIE", "LHR");

        assertEquals(1, routes.size());
        assertEquals(2, routes.get(0).getFlights().size());
    }

    @Test
    void cheapestUsesCombinedComparatorOnTie() {
        // beide Wege kosten 200 €, der Umweg über FRA wird zuerst gefunden;
        // bei Gleichstand muss der kürzere Direktflug gewinnen
        RoutePlanner planner = new RoutePlanner(new FlightGraph(List.of(
                createFlight(1, "VIE", "FRA", 60, 100.00, "08:00"),
                createFlight(2, "FRA", "LHR", 60, 100.00, "10:00"),
                createFlight(3, "VIE", "LHR", 120, 200.00, "09:00")
        )));

        Route route = planner.findRoute("VIE", "LHR", RouteCriterion.CHEAPEST);

        assertEquals(1, route.getFlights().size());
        assertEquals(3, route.getFlights().get(0).id());
    }
}
