package system;

import algorithms.Dijkstra;
import model.Route;
import structures.Graph;

public class Router {

    private Graph graph;

    public Router(Graph graph) {
        this.graph = graph;
    }

    public Route route(int fromId, int toId) {
        return Dijkstra.shortestPath(graph, fromId, toId);
    }

    public boolean blockRoad(int fromId, int toId) {
        return graph.blockRoad(fromId, toId);
    }

    public boolean unblockRoad(int fromId, int toId) {
        return graph.unblockRoad(fromId, toId);
    }

    public Graph getGraph() {
        return graph;
    }
}
