package at.hochschule.burgenland.bswe.algo.sort;

import at.hochschule.burgenland.bswe.algo.comparator.CombinedComparator;
import at.hochschule.burgenland.bswe.algo.comparator.DurationComparator;
import at.hochschule.burgenland.bswe.algo.comparator.PriceComparator;
import at.hochschule.burgenland.bswe.algo.model.Flight;
import at.hochschule.burgenland.bswe.algo.model.Route;
import at.hochschule.burgenland.bswe.algo.sorting.QuickSort;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuickSortTest {

    // Route mit nur einem Flug: Preis und Dauer der Route sind Preis und Dauer des Flugs
    private Route createRoute(int id, double price, int duration) {
        Flight flight = new Flight(id, "VIE", "LHR", "Austrian", "OS" + id, duration, price, LocalTime.of(8, 0));
        return new Route(id, List.of(flight));
    }

    private List<Integer> ids(List<Route> routes) {
        List<Integer> ids = new ArrayList<>();
        for (Route route : routes) {
            ids.add(route.getId());
        }
        return ids;
    }

    @Test
    void sortsNumbersAscending() {
        List<Integer> numbers = new ArrayList<>(List.of(5, 3, 8, 1, 9, 2));

        QuickSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 5, 8, 9), numbers);
    }

    @Test
    void sortsListWithDuplicates() {
        List<Integer> numbers = new ArrayList<>(List.of(4, 1, 4, 2, 1, 4));

        QuickSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(1, 1, 2, 4, 4, 4), numbers);
    }

    @Test
    void handlesEmptyList() {
        List<Integer> numbers = new ArrayList<>();

        QuickSort.sort(numbers, Comparator.naturalOrder());

        assertTrue(numbers.isEmpty());
    }

    @Test
    void handlesSingleElement() {
        List<Integer> numbers = new ArrayList<>(List.of(7));

        QuickSort.sort(numbers, Comparator.naturalOrder());

        assertEquals(List.of(7), numbers);
    }

    @Test
    void sortsAlreadySortedAndReversedLists() {
        List<Integer> sorted = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        List<Integer> reversed = new ArrayList<>(List.of(5, 4, 3, 2, 1));

        QuickSort.sort(sorted, Comparator.naturalOrder());
        QuickSort.sort(reversed, Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3, 4, 5), sorted);
        assertEquals(List.of(1, 2, 3, 4, 5), reversed);
    }

    @Test
    void sortsRandomListsLikeJavaSort() {
        Random random = new Random(42);

        for (int run = 0; run < 100; run++) {
            List<Integer> numbers = new ArrayList<>();
            for (int i = 0; i < 50; i++) {
                numbers.add(random.nextInt(20));
            }
            List<Integer> expected = new ArrayList<>(numbers);
            expected.sort(Comparator.naturalOrder());

            QuickSort.sort(numbers, Comparator.naturalOrder());

            assertEquals(expected, numbers);
        }
    }

    @Test
    void sortsRoutesByPrice() {
        List<Route> routes = new ArrayList<>(List.of(
                createRoute(1, 300.00, 150),
                createRoute(2, 120.00, 300),
                createRoute(3, 140.00, 230)
        ));

        QuickSort.sort(routes, new PriceComparator());

        assertEquals(List.of(2, 3, 1), ids(routes));
    }

    @Test
    void sortsRoutesByDuration() {
        List<Route> routes = new ArrayList<>(List.of(
                createRoute(1, 300.00, 150),
                createRoute(2, 120.00, 300),
                createRoute(3, 140.00, 230)
        ));

        QuickSort.sort(routes, new DurationComparator());

        assertEquals(List.of(1, 3, 2), ids(routes));
    }

    @Test
    void sortsRoutesByCombinedComparator() {
        // Route 1 und 2 kosten gleich viel, dann entscheidet die Dauer
        List<Route> routes = new ArrayList<>(List.of(
                createRoute(1, 100.00, 120),
                createRoute(2, 100.00, 90),
                createRoute(3, 80.00, 200)
        ));

        QuickSort.sort(routes, new CombinedComparator());

        assertEquals(List.of(3, 2, 1), ids(routes));
    }

    @Test
    void isNotStable() {
        // Route 1 und 2 kosten gleich viel, Route 1 steht vorne.
        // Route 2 (mittleres Element) wird als Pivot ans Ende getauscht und landet danach vor Route 1.
        // Merge Sort (stabil) würde 3, 1, 2 liefern.
        List<Route> routes = new ArrayList<>(List.of(
                createRoute(1, 100.00, 60),
                createRoute(2, 100.00, 60),
                createRoute(3, 50.00, 60)
        ));

        QuickSort.sort(routes, new PriceComparator());

        assertEquals(List.of(3, 2, 1), ids(routes));
    }
}