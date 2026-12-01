package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GraphTest {

    private Graph makeCampus() {
        Graph g = new Graph();
        g.addBuilding(101);
        g.addBuilding(102);
        g.addBuilding(201);
        g.addBuilding(301);
        g.addRoad(101, 102, 3);
        g.addRoad(101, 201, 5);
        g.addRoad(201, 301, 4);
        return g;
    }

    @Test
    void addsBuildingsAndCountsThem() {
        Graph g = makeCampus();
        assertEquals(4, g.size());
        assertTrue(g.hasBuilding(201));
        assertFalse(g.hasBuilding(999));
    }

    @Test
    void duplicateBuildingIsRejected() {
        Graph g = makeCampus();
        assertFalse(g.addBuilding(101));
        assertEquals(4, g.size());
    }

    @Test
    void roadWorksInBothDirections() {
        Graph g = makeCampus();
        assertEquals(3, g.getMinutes(101, 102));
        assertEquals(3, g.getMinutes(102, 101));
    }

    @Test
    void roadToUnknownBuildingIsRejected() {
        Graph g = makeCampus();
        assertFalse(g.addRoad(101, 999, 4));
        assertFalse(g.addRoad(101, 101, 4));
        assertFalse(g.addRoad(101, 102, 0));
    }

    @Test
    void neighboursListsConnectedBuildings() {
        Graph g = makeCampus();
        int[] n = g.neighbours(101);
        assertEquals(2, n.length);
        assertEquals(102, n[0]);
        assertEquals(201, n[1]);
        assertEquals(0, g.neighbours(999).length);
    }

    @Test
    void blockedRoadDisappearsFromNeighboursAndWeight() {
        Graph g = makeCampus();
        assertTrue(g.blockRoad(101, 201));
        assertTrue(g.isBlocked(201, 101));
        assertEquals(-1, g.getMinutes(101, 201));
        assertEquals(1, g.neighbours(101).length);
        assertEquals(102, g.neighbours(101)[0]);
    }

    @Test
    void unblockRestoresTheOriginalTime() {
        Graph g = makeCampus();
        g.blockRoad(101, 201);
        assertTrue(g.unblockRoad(101, 201));
        assertFalse(g.isBlocked(101, 201));
        assertEquals(5, g.getMinutes(101, 201));
        assertEquals(2, g.neighbours(101).length);
    }

    @Test
    void blockingARoadThatDoesNotExistFails() {
        Graph g = makeCampus();
        assertFalse(g.blockRoad(102, 301));
        assertFalse(g.blockRoad(999, 101));
        assertFalse(g.unblockRoad(102, 301));
    }

    @Test
    void stopsAtFiftyBuildings() {
        Graph g = new Graph();
        for (int i = 1; i <= 50; i++) {
            assertTrue(g.addBuilding(i));
        }
        assertFalse(g.addBuilding(51));
        assertEquals(50, g.size());
    }
}
