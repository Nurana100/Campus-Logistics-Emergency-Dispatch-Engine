package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Request;
import model.RequestType;
import org.junit.jupiter.api.Test;

class RequestQueueTest {

    private Request make(String id, int createdAt) {
        return new Request(id, RequestType.DELIVERY, 101, "P001", createdAt);
    }

    @Test
    void newQueueIsEmpty() {
        RequestQueue q = new RequestQueue();
        assertTrue(q.isEmpty());
        assertEquals(0, q.size());
    }

    @Test
    void nextOnEmptyQueueReturnsNull() {
        RequestQueue q = new RequestQueue();
        assertNull(q.next());
        assertNull(q.peek());
    }

    @Test
    void requestsComeOutInArrivalOrder() {
        RequestQueue q = new RequestQueue();
        q.submit(make("R001", 0));
        q.submit(make("R002", 5));
        q.submit(make("R003", 10));
        assertEquals(3, q.size());
        assertEquals("R001", q.next().getId());
        assertEquals("R002", q.next().getId());
        assertEquals("R003", q.next().getId());
        assertTrue(q.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        RequestQueue q = new RequestQueue();
        q.submit(make("R001", 0));
        assertEquals("R001", q.peek().getId());
        assertEquals(1, q.size());
    }

    @Test
    void maintenanceRequestsAreKeptToo() {
        RequestQueue q = new RequestQueue();
        q.submit(new Request("R010", RequestType.MAINTENANCE, 201, null, 3));
        Request r = q.next();
        assertEquals(RequestType.MAINTENANCE, r.getType());
        assertNull(r.getParcelId());
    }

    @Test
    void preemptedJobGoesBackToTheEnd() {
        RequestQueue q = new RequestQueue();
        q.submit(make("R001", 0));
        q.submit(make("R002", 5));
        Request taken = q.next();
        q.submit(taken);
        assertEquals("R002", q.next().getId());
        assertEquals("R001", q.next().getId());
    }
}
