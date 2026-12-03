package at.hochschule.burgenland.bswe.algo.routing;

import at.hochschule.burgenland.bswe.algo.model.Flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightGraph {

    // IATA code -> outbound flights (adjacency list)
    private final Map<String, List<Flight>> outgoingFlights = new HashMap<>();

    public FlightGraph(List<Flight> flights) {
        for (Flight flight : flights) {
            addAirport(flight.origin());
            // Please also enter the destination so that we know which airports are the final destinations
            addAirport(flight.destination());
            outgoingFlights.get(flight.origin()).add(flight);
        }
    }

    public List<Flight> getOutgoingFlights(String iata) {
        List<Flight> flights = outgoingFlights.get(iata);
        if (flights == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(flights);
    }

    public boolean containsAirport(String iata) {
        return outgoingFlights.containsKey(iata);
    }

    public int getAirportCount() {
        return outgoingFlights.size();
    }

    private void addAirport(String iata) {
        if (!outgoingFlights.containsKey(iata)) {
            outgoingFlights.put(iata, new ArrayList<>());
        }
    }
}
