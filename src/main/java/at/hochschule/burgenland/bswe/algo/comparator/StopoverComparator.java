package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Route;

import java.util.Comparator;

public class StopoverComparator implements Comparator<Route> {
    @Override
    public int compare(Route a, Route b) {
        return Integer.compare(a.getStopovers(),b.getStopovers());
    }
}
