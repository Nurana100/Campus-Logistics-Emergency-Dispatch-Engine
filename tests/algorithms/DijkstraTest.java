package algorithms;

import static org.junit.jupiter.api.Assertions.*;

import model.Route;
import org.junit.jupiter.api.Test;
import structures.Graph;

class DijkstraTest {

    private Graph makeCampus() {
        Graph g = new Graph();
        g.addBuilding(101);
        g.addBuilding(102);
        g.addBuilding(103);
        g.addBuilding(201);
        g.addBuilding(202);
        g.addBuilding(301);
        g.addRoad(101, 102, 4);
        g.addRoad(101, 103, 1);
        g.addRoad(101, 202, 2);
        g.addRoad(103, 102, 2);
        g.addRoad(103, 201, 5);
        g.addRoad(102, 201, 1);
        g.addRoad(102, 301, 7);
        g.addRoad(201, 301, 3);
        g.addRoad(202, 301, 20);
        return g;
    }

    @Test
    void findsTheCheapestRoute() {
        Route r = Dijkstra.shortestPath(makeCampus(), 101, 301);
        assertEquals(7, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 103, 102, 201, 301}, r.getPath());
    }

    @Test
    void blockedRoadMakesTheRouteChange() {
        Graph g = makeCampus();
        g.blockRoad(103, 102);
        Route r = Dijkstra.shortestPath(g, 101, 301);
        assertEquals(8, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 102, 201, 301}, r.getPath());
    }

    @Test
    void unblockingBringsTheOldRouteBack() {
        Graph g = makeCampus();
        g.blockRoad(103, 102);
        g.unblockRoad(103, 102);
        Route r = Dijkstra.shortestPath(g, 101, 301);
        assertEquals(7, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 103, 102, 201, 301}, r.getPath());
    }

    @Test
    void longDetourWhenTheDirectRoadIsBlocked() {
        Graph g = makeCampus();
        g.blockRoad(101, 202);
        Route r = Dijkstra.shortestPath(g, 101, 202);
        assertEquals(27, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 103, 102, 201, 301, 202}, r.getPath());
    }

    @Test
    void returnsNullWhenEveryRoadToTheTargetIsBlocked() {
        Graph g = makeCampus();
        g.blockRoad(102, 301);
        g.blockRoad(201, 301);
        g.blockRoad(202, 301);
        assertNull(Dijkstra.shortestPath(g, 101, 301));
    }

    @Test
    void sameStartAndEndGivesZeroMinutes() {
        Route r = Dijkstra.shortestPath(makeCampus(), 201, 201);
        assertEquals(0, r.getTotalMinutes());
        assertArrayEquals(new int[] {201}, r.getPath());
    }

    @Test
    void unknownBuildingGivesNull() {
        assertNull(Dijkstra.shortestPath(makeCampus(), 101, 999));
        assertNull(Dijkstra.shortestPath(makeCampus(), 999, 101));
    }

    @Test
    void routeWorksBothDirections() {
        Route r = Dijkstra.shortestPath(makeCampus(), 301, 101);
        assertEquals(7, r.getTotalMinutes());
        assertArrayEquals(new int[] {301, 201, 102, 103, 101}, r.getPath());
    }
}
