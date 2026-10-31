package at.hochschule.burgenland.bswe.algo.algorithm;

import at.hochschule.burgenland.bswe.algo.model.Flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightSearch {
    private final Map<String, List<Flight>> flightsByOrigin = new HashMap<>();
    private final Map<String, List<Flight>> flightsByDestination = new HashMap<>();

    public FlightSearch(List<Flight> flights) {
        for (Flight flight : flights) {
            if (!flightsByOrigin.containsKey(flight.origin())) {
                flightsByOrigin.put(flight.origin(), new ArrayList<>());
            }
            flightsByOrigin.get(flight.origin()).add(flight);

            if (!flightsByDestination.containsKey(flight.destination())) {
                flightsByDestination.put(flight.destination(), new ArrayList<>());
            }
            flightsByDestination.get(flight.destination()).add(flight);

        }

    }

    public List<Flight> findByOrigin(String origin) {
        List<Flight> foundFlights = flightsByOrigin.get(origin);
        if (foundFlights == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(foundFlights);
    }

    public List<Flight> findByDestination(String destination) {
        List<Flight> foundFlights = flightsByDestination.get(destination);
        if (foundFlights == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(foundFlights);
    }


}
