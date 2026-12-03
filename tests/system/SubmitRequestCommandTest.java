package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Request;
import model.RequestType;
import org.junit.jupiter.api.Test;

class SubmitRequestCommandTest {

    private Request make(String id) {
        return new Request(id, RequestType.DELIVERY, 101, "P001", 0);
    }

    @Test
    void executeAddsTheRequest() {
        RequestQueue queue = new RequestQueue();
        SubmitRequestCommand cmd = new SubmitRequestCommand(queue, make("R001"));
        cmd.execute();
        assertEquals(1, queue.size());
        assertEquals("R001", queue.peek().getId());
    }

    @Test
    void undoRemovesOnlyThatRequestAndKeepsOrder() {
        RequestQueue queue = new RequestQueue();
        queue.submit(make("R001"));
        queue.submit(make("R002"));
        SubmitRequestCommand cmd = new SubmitRequestCommand(queue, make("R003"));
        cmd.execute();
        queue.submit(make("R004"));
        cmd.undo();
        assertEquals(3, queue.size());
        assertEquals("R001", queue.next().getId());
        assertEquals("R002", queue.next().getId());
        assertEquals("R004", queue.next().getId());
    }

    @Test
    void undoOnAnEmptyQueueDoesNotCrash() {
        RequestQueue queue = new RequestQueue();
        SubmitRequestCommand cmd = new SubmitRequestCommand(queue, make("R001"));
        cmd.undo();
        assertTrue(queue.isEmpty());
    }

    @Test
    void redoAddsTheRequestAgain() {
        RequestQueue queue = new RequestQueue();
        SubmitRequestCommand cmd = new SubmitRequestCommand(queue, make("R001"));
        cmd.execute();
        cmd.undo();
        assertTrue(queue.isEmpty());
        cmd.execute();
        assertEquals(1, queue.size());
    }

    @Test
    void describeNamesTheRequest() {
        SubmitRequestCommand cmd = new SubmitRequestCommand(new RequestQueue(), make("R007"));
        assertEquals("Submit request R007", cmd.describe());
    }
}
