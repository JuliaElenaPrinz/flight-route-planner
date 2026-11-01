package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Route;

import java.util.Comparator;

public class CombinedComparator implements Comparator<Route> {
    private final Comparator<Route> price = new PriceComparator();
    private final Comparator<Route> duration = new DurationComparator();
    private final Comparator<Route> stopover = new StopoverComparator();

    @Override
    public int compare(Route a, Route b) {
        int result = price.compare(a, b);
        if (result != 0) {
            return result;
        }
        result = duration.compare(a, b);
        if (result != 0){
            return result;
        }
        return stopover.compare(a, b);
    }
}
