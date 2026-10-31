package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StopoverComparatorTest {
    private Flight flight1;
    private Flight flight2;
    private Flight flight3;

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
        flight3 = new Flight(
                4, "VIE", "AMS", "KLM", "KL1004",
                115, 80.00, LocalTime.of(6, 30)
        );
    }

    @Test
    void fewerStopoversComeBeforeMoreStopovers() {
        Route routeA = new Route(1, List.of(flight3));
        Route routeB = new Route(2, List.of(flight1, flight2));

        StopoverComparator stopoverComparator = new StopoverComparator();
        int result = stopoverComparator.compare(routeA, routeB);

        assertTrue(result < 0);
    }

    @Test
    void moreStopoversComeAfterFewerStopovers() {
        Route routeA = new Route(1, List.of(flight1, flight2));
        Route routeB = new Route(2, List.of(flight3));

        StopoverComparator stopoverComparator = new StopoverComparator();
        int result = stopoverComparator.compare(routeA, routeB);

        assertTrue(result > 0);
    }

    @Test
    void returnsZeroWhenRoutesHaveEqualStopovers(){
        Flight flight4 = new Flight(
                5,"AMS","LHR","KLM","KL1005",
                80,70.00,LocalTime.of(9,15)
        );
        Route routeA = new Route(1, List.of(flight1, flight2));
        Route routeB = new Route(2, List.of(flight3, flight4));

        StopoverComparator stopoverComparator = new StopoverComparator();
        int result = stopoverComparator.compare(routeA, routeB);

        assertEquals(0,result);
    }
}
