package at.hochschule.burgenland.bswe.algo.routing;

import at.hochschule.burgenland.bswe.algo.model.Route;

public class RoutePlanner {

    private final FlightGraph graph;

    public RoutePlanner(FlightGraph graph) {
        this.graph = graph;
    }

    // TODO: Suche implementieren, vorerst nur Basis für das Menü
    public Route findRoute(String origin, String destination, RouteCriterion criterion) {
        return null;
    }
}
