package at.hochschule.burgenland.bswe.algo.algorithm;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FlightSearchTest {
    private Flight flight1;
    private Flight flight2;
    private Flight flight3;
    private Flight flight4;

    @BeforeEach
    void setUp() {
        flight1 = new Flight(
                1, "VIE", "LHR", "Austrian", "OS1001",
                150,220.00,LocalTime.of(8,0
        ));
        flight2 = new Flight(
                2, "VIE", "FRA", "Austrian", "OS1002",
                90,65.00,LocalTime.of(7,0
        ));
        flight3 = new Flight(
                3, "FRA", "LHR", "Lufthansa", "LH1003",
                95,75.00,LocalTime.of(9,15
        ));
        flight4 = new Flight(
                17, "FRA", "VIE", "Austrian", "OS1017",
                85,65.00,LocalTime.of(18,35
        ));


    }


    @Test
    void findOnlyFlightsWithMatchingOrigin(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByOrigin("VIE");

        assertEquals(List.of(flight1,flight2), foundFlights);

    }
    @Test
    void findOnlyFlightsWithMatchingDestination(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByDestination("LHR");

        assertEquals(List.of(flight1,flight3), foundFlights);

    }
    @Test
    void findOnlyFlightsWithMatchingAirline(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByAirline("Austrian");

        assertEquals(List.of(flight1,flight2,flight4), foundFlights);

    }
    @Test
    void findOnlyFlightsWithMatchingFlightNumber(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByFlightNumber("OS1017");

        assertEquals(List.of(flight4), foundFlights);

    }

    @Test
    void returnsEmptyListWhenNoFlightsMatchOrigin(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByOrigin("LHR");

        assertTrue(foundFlights.isEmpty());
    }
    @Test
    void returnsEmptyListWhenNoFlightsMatchDestination(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByDestination("JFK");

        assertTrue(foundFlights.isEmpty());
    }
    @Test
    void returnsEmptyListWhenNoFlightsMatchAirline(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByAirline("Air France");

        assertTrue(foundFlights.isEmpty());
    }
    @Test
    void returnsEmptyListWhenNoFlightsMatchFlightNumber(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByFlightNumber("UA1010");

        assertTrue(foundFlights.isEmpty());
    }

    @Test
    void changingReturnedListDoesNotChangeSearchResults(){
        List<Flight> flights = List.of(flight1,flight2,flight3,flight4);

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByOrigin("VIE");
        foundFlights.clear();

        foundFlights = fs.findByOrigin("VIE");

        assertEquals(List.of(flight1,flight2), foundFlights);
    }

    @Test
    void returnsEmptyListWhenNoFlightsAreProvided(){
        List<Flight> flights = List.of();

        FlightSearch fs = new FlightSearch(flights);
        List<Flight> foundFlights = fs.findByOrigin("VIE");

        assertTrue(foundFlights.isEmpty());
    }

}
