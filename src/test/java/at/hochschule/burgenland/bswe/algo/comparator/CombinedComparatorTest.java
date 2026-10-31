package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CombinedComparatorTest {

    @Test
    void priceTakesPriorityOverDurationAndStopovers() {
        Flight flight1 = new Flight(
                1, "VIE", "FRA", "Austrian", "OS1001",
                90, 65.00, LocalTime.of(7, 0)
        );

        Flight flight2 = new Flight(
                2, "FRA", "LHR", "Lufthansa", "LH1002",
                95, 75.00, LocalTime.of(9, 15)
        );

        Flight flight3 = new Flight(
                3, "VIE", "LHR", "Austrian", "OS1003",
                150, 220.00, LocalTime.of(8, 0)
        );

        Route routeA = new Route(1, List.of(flight1, flight2));
        Route routeB = new Route(2, List.of(flight3));

        CombinedComparator combinedComparator = new CombinedComparator();

        int result = combinedComparator.compare(routeA, routeB);
        assertTrue(result < 0);

        int reverseResult = combinedComparator.compare(routeB, routeA);
        assertTrue(reverseResult > 0);
    }

    @Test
    void durationTakesPriorityOverStopoversWhenPricesAreEqual() {
        Flight flight1 = new Flight(
                1, "VIE", "FRA", "Austrian", "OS1001",
                90, 65.00, LocalTime.of(7, 0)
        );

        Flight flight2 = new Flight(
                2, "FRA", "LHR", "Lufthansa", "LH1002",
                95, 75.00, LocalTime.of(9, 15)
        );

        Flight flight3 = new Flight(
                3, "VIE", "LHR", "Austrian", "OS1003",
                300, 140.00, LocalTime.of(8, 0)
        );

        Route routeA = new Route(1, List.of(flight1, flight2));
        Route routeB = new Route(2, List.of(flight3));

        CombinedComparator combinedComparator = new CombinedComparator();
        int result = combinedComparator.compare(routeA, routeB);

        assertTrue(result < 0);

        int reverseResult = combinedComparator.compare(routeB, routeA);
        assertTrue(reverseResult > 0);
    }

    @Test
    void fewerStopoversWinWhenPricesAndDurationsAreEqual() {
        Flight flight1 = new Flight(
                1, "VIE", "FRA", "Austrian", "OS1001",
                90, 65.00, LocalTime.of(7, 0)
        );

        Flight flight2 = new Flight(
                2, "FRA", "LHR", "Lufthansa", "LH1002",
                95, 75.00, LocalTime.of(9, 15)
        );

        Flight flight3 = new Flight(
                3, "VIE", "LHR", "Austrian", "OS1003",
                230, 140.00, LocalTime.of(8, 0)
        );

        Route routeA = new Route(1, List.of(flight3));
        Route routeB = new Route(2, List.of(flight1, flight2));

        CombinedComparator combinedComparator = new CombinedComparator();
        int result = combinedComparator.compare(routeA, routeB);

        assertTrue(result < 0);

        int reverseResult = combinedComparator.compare(routeB, routeA);
        assertTrue(reverseResult > 0);
    }

    @Test
    void returnsZeroWhenAllCriteriaAreEqual() {
        Flight flight1 = new Flight(
                1, "VIE", "FRA", "Austrian", "OS1001",
                90, 100.00, LocalTime.of(7, 0)
        );

        Flight flight2 = new Flight(
                2, "VIE", "FRA", "Lufthansa", "LH1002",
                90, 100.00, LocalTime.of(14, 0)
        );

        Route routeA = new Route(1, List.of(flight1));
        Route routeB = new Route(2, List.of(flight2));

        CombinedComparator combinedComparator = new CombinedComparator();
        int result = combinedComparator.compare(routeA, routeB);

        assertEquals(0, result);
    }
}
