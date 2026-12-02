package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Route;
import org.junit.jupiter.api.Test;
import structures.Graph;

class RouterTest {

    private Router makeRouter() {
        Graph g = new Graph();
        g.addBuilding(101);
        g.addBuilding(102);
        g.addBuilding(201);
        g.addRoad(101, 102, 2);
        g.addRoad(102, 201, 3);
        g.addRoad(101, 201, 10);
        return new Router(g);
    }

    @Test
    void routeUsesTheCheapestRoad() {
        Route r = makeRouter().route(101, 201);
        assertEquals(5, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 102, 201}, r.getPath());
    }

    @Test
    void blockingARoadRecalculatesTheRoute() {
        Router router = makeRouter();
        assertTrue(router.blockRoad(101, 102));
        Route r = router.route(101, 201);
        assertEquals(10, r.getTotalMinutes());
        assertArrayEquals(new int[] {101, 201}, r.getPath());
    }

    @Test
    void unblockingRestoresTheFastRoute() {
        Router router = makeRouter();
        router.blockRoad(101, 102);
        assertTrue(router.unblockRoad(101, 102));
        assertEquals(5, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void noRouteWhenEverythingIsBlocked() {
        Router router = makeRouter();
        router.blockRoad(101, 102);
        router.blockRoad(101, 201);
        assertNull(router.route(101, 201));
    }

    @Test
    void blockingAMissingRoadFails() {
        Router router = makeRouter();
        assertFalse(router.blockRoad(101, 999));
        assertFalse(router.unblockRoad(201, 999));
    }
}
