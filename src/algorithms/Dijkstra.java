package algorithms;

import model.Route;
import structures.Graph;
import structures.MinHeap;

public class Dijkstra {

    private static final int INF = 1000000000;

    private static class Item implements Comparable<Item> {
        int distance;
        int vertex;

        Item(int distance, int vertex) {
            this.distance = distance;
            this.vertex = vertex;
        }

        public int compareTo(Item other) {
            return distance - other.distance;
        }
    }

    public static Route shortestPath(Graph g, int fromId, int toId) {
        int from = g.indexOf(fromId);
        int to = g.indexOf(toId);
        if (from == -1 || to == -1) {
            return null;
        }

        int n = g.size();
        int[] dist = new int[n];
        int[] parent = new int[n];
        for (int i = 0; i < n; i++) {
            dist[i] = INF;
            parent[i] = -1;
        }
        dist[from] = 0;

        MinHeap<Item> heap = new MinHeap<>();
        heap.insert(new Item(0, from));

        while (!heap.isEmpty()) {
            Item top = heap.extractMin();
            int d = top.distance;
            int u = top.vertex;
            if (d != dist[u]) {
                continue;
            }
            int[] next = g.neighbours(g.idAt(u));
            for (int k = 0; k < next.length; k++) {
                int v = g.indexOf(next[k]);
                int w = g.getMinutes(g.idAt(u), next[k]);
                if (d + w < dist[v]) {
                    dist[v] = d + w;
                    parent[v] = u;
                    heap.insert(new Item(dist[v], v));
                }
            }
        }

        if (dist[to] == INF) {
            return null;
        }

        int length = 0;
        for (int v = to; v != -1; v = parent[v]) {
            length++;
        }
        int[] path = new int[length];
        int v = to;
        for (int i = length - 1; i >= 0; i--) {
            path[i] = g.idAt(v);
            v = parent[v];
        }
        return new Route(path, dist[to]);
    }
}
