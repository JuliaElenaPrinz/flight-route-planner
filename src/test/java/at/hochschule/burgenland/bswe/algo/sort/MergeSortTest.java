package at.hochschule.burgenland.bswe.algo.sort;

import at.hochschule.burgenland.bswe.algo.comparator.CombinedComparator;
import at.hochschule.burgenland.bswe.algo.comparator.DurationComparator;
import at.hochschule.burgenland.bswe.algo.comparator.PriceComparator;
import at.hochschule.burgenland.bswe.algo.comparator.StopoverComparator;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import at.hochschule.burgenland.bswe.algo.sorting.MergeSort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


import static org.junit.jupiter.api.Assertions.*;

public class MergeSortTest {

    private Route directRoute;
    private Route routeWithStopover;
    private Route cheapestRoute;
    private Route fastestRoute;
    private List<Route> routes;

    @BeforeEach
    void setUp() {
        // 100 Euro, 90 Minuten, kein Umstieg
        directRoute = new Route(1, List.of(
                new Flight(
                        1, "VIE", "LHR", "Austrian", "OS1001",
                        90, 100.00, LocalTime.of(8, 0)
                )
        ));

        // 100 Euro, 90 Minuten inklusive Wartezeit, ein Umstieg
        routeWithStopover = new Route(2, List.of(
                new Flight(
                        2, "VIE", "FRA", "Austrian", "OS1002",
                        30, 40.00, LocalTime.of(8, 0)
                ),
                new Flight(
                        3, "FRA", "LHR", "Lufthansa", "LH1003",
                        30, 60.00, LocalTime.of(9, 0)
                )
        ));

        // 80 Euro, 120 Minuten, kein Umstieg
        cheapestRoute = new Route(3, List.of(
                new Flight(
                        4, "VIE", "LHR", "Austrian", "OS1004",
                        120, 80.00, LocalTime.of(8, 0)
                )
        ));

        // 200 Euro, 60 Minuten, kein Umstieg
        fastestRoute = new Route(4, List.of(
                new Flight(
                        5, "VIE", "LHR", "Austrian", "OS1005",
                        60, 200.00, LocalTime.of(8, 0)
                )
        ));

        routes = new ArrayList<>(List.of(
                fastestRoute,
                routeWithStopover,
                cheapestRoute,
                directRoute
        ));
    }

    @Test
    void sortsNumbersAscending() {
        List<Integer> numbers = new ArrayList<>(
                List.of(5, -2, 8, 1, 5, 0, -2)
        );

        MergeSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(-2, -2, 0, 1, 5, 5, 8), numbers);
    }

    @Test
    void keepsAlreadySortedListInOrder() {
        List<Integer> numbers = new ArrayList<>(
                List.of(1, 2, 3, 4)
        );

        MergeSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4), numbers);
    }

    @Test
    void sortsReverseOrderedList() {
        List<Integer> numbers = new ArrayList<>(
                List.of(4, 3, 2, 1)
        );

        MergeSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4), numbers);
    }

    @Test
    void handlesEmptyList() {
        List<Integer> numbers = new ArrayList<>();

        MergeSort.sort(numbers, Comparator.naturalOrder());

        assertTrue(numbers.isEmpty());
    }

    @Test
    void handlesSingleElement() {
        List<Integer> numbers = new ArrayList<>(List.of(7));

        MergeSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(7), numbers);
    }

    @Test
    void sortsNumbersDescending() {
        List<Integer> numbers = new ArrayList<>(
                List.of(2, 5, 1, 3)
        );

        MergeSort.sort(numbers, Comparator.reverseOrder());

        assertEquals(List.of(5, 3, 2, 1), numbers);
    }

    @Test
    void sortsRoutesByPrice() {
        MergeSort.sort(routes, new PriceComparator());

        assertEquals(List.of(
                cheapestRoute,
                routeWithStopover,
                directRoute,
                fastestRoute
        ), routes);
    }

    @Test
    void sortsRoutesByDuration() {
        MergeSort.sort(routes, new DurationComparator());

        assertEquals(List.of(
                fastestRoute,
                routeWithStopover,
                directRoute,
                cheapestRoute
        ), routes);
    }

    @Test
    void sortsRoutesByStopovers() {
        MergeSort.sort(routes, new StopoverComparator());

        assertEquals(List.of(
                fastestRoute,
                cheapestRoute,
                directRoute,
                routeWithStopover
        ), routes);
    }

    @Test
    void sortsRoutesByCombinedCriteria() {
        MergeSort.sort(routes, new CombinedComparator());

        assertEquals(List.of(
                cheapestRoute,
                directRoute,
                routeWithStopover,
                fastestRoute
        ), routes);
    }

    @Test
    void keepsOriginalOrderWhenPricesAreEqual() {
        List<Route> equalPriceRoutes = new ArrayList<>(
                List.of(routeWithStopover, directRoute)
        );

        MergeSort.sort(equalPriceRoutes, new PriceComparator());

        assertSame(routeWithStopover, equalPriceRoutes.get(0));
        assertSame(directRoute, equalPriceRoutes.get(1));
    }
}

