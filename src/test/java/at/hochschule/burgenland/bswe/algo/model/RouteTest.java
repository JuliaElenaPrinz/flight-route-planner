package at.hochschule.burgenland.bswe.algo.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RouteTest {

    private Flight createFlight(int id, String origin, String destination, int duration, double price, String departureTime) {
        return new Flight(id, origin, destination, "Austrian", "OS" + id, duration, price, LocalTime.parse(departureTime));
    }

    @Test
    void directFlightHasNoStopovers() {
        Route route = new Route(1,List.of(createFlight(1, "VIE", "LHR", 150, 220.00, "08:00")));

        assertEquals(220.00, route.getTotalPrice(), 0.001);
        assertEquals(150, route.getTotalDuration());
        assertEquals(0, route.getStopovers());
    }

    @Test
    void totalPriceIsSumOfAllFlights() {
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(2, "FRA", "LHR", 95, 75.50, "09:15")
        ));

        assertEquals(140.50, route.getTotalPrice(), 0.001);
    }

    @Test
    void totalDurationIncludesWaitingTime() {
        // Ankunft FRA 08:30, Abflug 09:15 → 45 Minuten warten
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(2, "FRA", "LHR", 95, 75.00, "09:15")
        ));

        assertEquals(90 + 45 + 95, route.getTotalDuration());
        assertEquals(1, route.getStopovers());
    }

    @Test
    void transferUnder20MinutesTakesFlightNextDay() {
        // Ankunft 08:30, Abflug 08:40 → nur 10 Minuten, also erst am nächsten Tag
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(2, "FRA", "LHR", 95, 75.00, "08:40")
        ));

        assertEquals(90 + 10 + 24 * 60 + 95, route.getTotalDuration());
    }

    @Test
    void transferOfExactly20MinutesIsAllowed() {
        // Ankunft 08:30, Abflug 08:50
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "07:00"),
                createFlight(2, "FRA", "LHR", 95, 75.00, "08:50")
        ));

        assertEquals(90 + 20 + 95, route.getTotalDuration());
    }

    @Test
    void connectingFlightAfterMidnight() {
        // Ankunft 23:30, Abflug 01:00 am nächsten Tag → 90 Minuten warten
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 90, 65.00, "22:00"),
                createFlight(2, "FRA", "LHR", 95, 75.00, "01:00")
        ));

        assertEquals(90 + 90 + 95, route.getTotalDuration());
    }

    @Test
    void routeWithThreeStopovers() {
        Route route = new Route(1,List.of(
                createFlight(1, "VIE", "FRA", 60, 50.00, "06:00"),
                createFlight(2, "FRA", "AMS", 60, 60.00, "07:30"),
                createFlight(3, "AMS", "LHR", 60, 70.00, "09:00"),
                createFlight(4, "LHR", "JFK", 480, 400.00, "11:00")
        ));

        // 60 + 30 + 60 + 30 + 60 + 60 + 480
        assertEquals(780, route.getTotalDuration());
        assertEquals(580.00, route.getTotalPrice(), 0.001);
        assertEquals(3, route.getStopovers());
    }

    @Test
    void emptyRouteThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Route(1,new ArrayList<>()));
    }

    @Test
    void changingOriginalListDoesNotChangeRoute() {
        List<Flight> flights = new ArrayList<>();
        flights.add(createFlight(1, "VIE", "LHR", 150, 220.00, "08:00"));
        Route route = new Route(1,flights);

        flights.add(createFlight(2, "LHR", "JFK", 480, 400.00, "12:00"));

        assertEquals(0, route.getStopovers());
    }
}
