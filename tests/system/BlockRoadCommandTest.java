package system;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import structures.Graph;

class BlockRoadCommandTest {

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
    void executeBlocksAndUndoRestores() {
        Router router = makeRouter();
        BlockRoadCommand cmd = new BlockRoadCommand(router, 101, 102);
        cmd.execute();
        assertTrue(cmd.wasApplied());
        assertEquals(10, router.route(101, 201).getTotalMinutes());
        cmd.undo();
        assertEquals(5, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void blockingAMissingRoadDoesNothing() {
        Router router = makeRouter();
        BlockRoadCommand cmd = new BlockRoadCommand(router, 101, 999);
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertEquals(5, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void alreadyBlockedRoadStaysBlockedAfterUndo() {
        Router router = makeRouter();
        router.blockRoad(101, 102);
        BlockRoadCommand cmd = new BlockRoadCommand(router, 101, 102);
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertTrue(router.getGraph().isBlocked(101, 102));
    }

    @Test
    void redoBlocksTheRoadAgain() {
        Router router = makeRouter();
        BlockRoadCommand cmd = new BlockRoadCommand(router, 101, 102);
        cmd.execute();
        cmd.undo();
        cmd.execute();
        assertEquals(10, router.route(101, 201).getTotalMinutes());
    }

    @Test
    void describeNamesTheRoad() {
        BlockRoadCommand cmd = new BlockRoadCommand(makeRouter(), 101, 102);
        assertEquals("Block road 101-102", cmd.describe());
    }
}
