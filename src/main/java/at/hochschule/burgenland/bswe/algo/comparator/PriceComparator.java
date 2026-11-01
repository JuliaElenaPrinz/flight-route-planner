package at.hochschule.burgenland.bswe.algo.comparator;

import at.hochschule.burgenland.bswe.algo.model.Route;

import java.util.Comparator;

public class PriceComparator implements Comparator<Route> {

    @Override
    public int compare(Route a, Route b) {
        return Double.compare(a.getTotalPrice(), b.getTotalPrice());
    }
}
