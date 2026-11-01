package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DurationComparatorTest {

    private Flight flight1;
    private Flight flight2;

    @BeforeEach
    void setUp() {
        flight1 = new Flight(
                2, "VIE", "FRA", "Austrian", "OS1002",
                90, 65.00, LocalTime.of(7, 0)
        );

        flight2 = new Flight(
                3, "FRA", "LHR", "Lufthansa", "LH1003",
                95, 75.00, LocalTime.of(9, 15)
        );

    }

    @Test
    void shorterRouteComesBeforeLongerRoute() {

        Route routeA = new Route(1, List.of(flight1));
        Route routeB = new Route(2, List.of(flight2));

        DurationComparator durationComparator = new DurationComparator();
        int result = durationComparator.compare(routeA, routeB);

        assertTrue(result < 0);

    }
    @Test
    void longerRouteComesAfterShorterRoute() {

        Route routeA = new Route(1, List.of(flight2));
        Route routeB = new Route(2, List.of(flight1));

        DurationComparator durationComparator = new DurationComparator();
        int result = durationComparator.compare(routeA, routeB);

        assertTrue(result > 0);

    }

    @Test
    void returnsZeroWhenRoutesHaveEqualDurations() {
        Flight flight1 = new Flight(
                2, "VIE", "FRA", "Austrian", "OS1002",
                90, 65.00, LocalTime.of(7, 0)
        );
        Flight flight2 = new Flight(
                3, "FRA", "LHR", "Lufthansa", "LH1003",
                90, 75.00, LocalTime.of(9, 15)
        );
        Route routeA = new Route(1, List.of(flight1));
        Route routeB = new Route(2, List.of(flight2));

        DurationComparator durationComparator = new DurationComparator();
        int result = durationComparator.compare(routeA, routeB);

        assertEquals(0, result);


    }


}
