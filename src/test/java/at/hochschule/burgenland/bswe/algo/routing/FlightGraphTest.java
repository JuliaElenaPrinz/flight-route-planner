package at.hochschule.burgenland.bswe.algo.routing;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightGraphTest {

    private Flight createFlight(int id, String origin, String destination) {
        return new Flight(id, origin, destination, "Austrian", "OS" + id, 90, 100.00, LocalTime.parse("08:00"));
    }

    @Test
    void outgoingFlightsAreGroupedByOrigin() {
        FlightGraph graph = new FlightGraph(List.of(
                createFlight(1, "VIE", "LHR"),
                createFlight(2, "VIE", "FRA"),
                createFlight(3, "FRA", "LHR")
        ));

        assertEquals(2, graph.getOutgoingFlights("VIE").size());
        assertEquals(1, graph.getOutgoingFlights("FRA").size());
        assertEquals("LHR", graph.getOutgoingFlights("FRA").get(0).destination());
    }

    @Test
    void destinationOnlyAirportHasNoOutgoingFlights() {
        FlightGraph graph = new FlightGraph(List.of(createFlight(1, "VIE", "LHR")));

        assertTrue(graph.containsAirport("LHR"));
        assertTrue(graph.getOutgoingFlights("LHR").isEmpty());
        assertEquals(2, graph.getAirportCount());
    }

    @Test
    void unknownAirportReturnsEmptyList() {
        FlightGraph graph = new FlightGraph(List.of(createFlight(1, "VIE", "LHR")));

        assertFalse(graph.containsAirport("JFK"));
        assertTrue(graph.getOutgoingFlights("JFK").isEmpty());
    }

    @Test
    void emptyFlightListGivesEmptyGraph() {
        FlightGraph graph = new FlightGraph(new ArrayList<>());

        assertEquals(0, graph.getAirportCount());
    }

    @Test
    void changingReturnedListDoesNotChangeGraph() {
        FlightGraph graph = new FlightGraph(List.of(createFlight(1, "VIE", "LHR")));

        graph.getOutgoingFlights("VIE").add(createFlight(2, "VIE", "FRA"));

        assertEquals(1, graph.getOutgoingFlights("VIE").size());
    }
}
