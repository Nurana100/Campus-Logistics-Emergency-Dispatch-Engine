package system;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import structures.Graph;

class UnblockRoadCommandTest {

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
    void executeUnblocksAndUndoBlocksAgain() {
        Router router = makeRouter();
        router.blockRoad(101, 102);
        UnblockRoadCommand cmd = new UnblockRoadCommand(router, 101, 102);
        cmd.execute();
        assertTrue(cmd.wasApplied());
        assertEquals(5, router.route(101, 201).getTotalMinutes());
        cmd.undo();
        assertEquals(10, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void unblockingAnOpenRoadDoesNothing() {
        Router router = makeRouter();
        UnblockRoadCommand cmd = new UnblockRoadCommand(router, 101, 102);
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertFalse(router.getGraph().isBlocked(101, 102));
        assertEquals(5, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void describeNamesTheRoad() {
        UnblockRoadCommand cmd = new UnblockRoadCommand(makeRouter(), 101, 102);
        assertEquals("Unblock road 101-102", cmd.describe());
    }
}
