package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ArrayQueueTest {

    @Test
    void newQueueIsEmpty() {
        ArrayQueue<Integer> q = new ArrayQueue<>();
        assertTrue(q.isEmpty());
        assertEquals(0, q.size());
    }

    @Test
    void dequeueOnEmptyQueueReturnsNull() {
        ArrayQueue<String> q = new ArrayQueue<>();
        assertNull(q.dequeue());
        assertNull(q.peek());
    }

    @Test
    void firstInIsFirstOut() {
        ArrayQueue<String> q = new ArrayQueue<>();
        q.enqueue("R001");
        q.enqueue("R002");
        q.enqueue("R003");
        assertEquals("R001", q.dequeue());
        assertEquals("R002", q.dequeue());
        assertEquals("R003", q.dequeue());
        assertTrue(q.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        ArrayQueue<Integer> q = new ArrayQueue<>();
        q.enqueue(7);
        assertEquals(7, q.peek());
        assertEquals(1, q.size());
    }

    @Test
    void keepsOrderAfterWrapAroundAndResize() {
        ArrayQueue<Integer> q = new ArrayQueue<>();
        for (int i = 0; i < 8; i++) {
            q.enqueue(i);
        }
        for (int i = 0; i < 5; i++) {
            q.dequeue();
        }
        for (int i = 8; i < 40; i++) {
            q.enqueue(i);
        }
        int expected = 5;
        while (!q.isEmpty()) {
            assertEquals(expected, q.dequeue());
            expected++;
        }
        assertEquals(40, expected);
    }
}
