package at.hochschule.burgenland.bswe.algo.algorithm;

import at.hochschule.burgenland.bswe.algo.model.Flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlightSearch {
    private final Map<String, List<Flight>> flightsByOrigin = new HashMap<>();

    public FlightSearch(List<Flight> flights) {
        for (Flight flight : flights) {
            if (!flightsByOrigin.containsKey(flight.origin())) {
                flightsByOrigin.put(flight.origin(), new ArrayList<>());
            }
            flightsByOrigin.get(flight.origin()).add(flight);

        }
    }
    public List<Flight> findByOrigin(String origin){
        List<Flight> foundFlights = flightsByOrigin.get(origin);
        if (foundFlights == null){
            return new ArrayList<>();
        }
        return new ArrayList<>(foundFlights);

    }

}
