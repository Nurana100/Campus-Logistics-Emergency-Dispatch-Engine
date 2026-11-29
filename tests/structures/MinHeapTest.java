package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MinHeapTest {

    @Test
    void newHeapIsEmpty() {
        MinHeap<Integer> h = new MinHeap<>();
        assertTrue(h.isEmpty());
        assertEquals(0, h.size());
    }

    @Test
    void extractMinOnEmptyHeapReturnsNull() {
        MinHeap<Integer> h = new MinHeap<>();
        assertNull(h.extractMin());
        assertNull(h.peek());
    }

    @Test
    void smallestComesOutFirst() {
        MinHeap<Integer> h = new MinHeap<>();
        h.insert(50);
        h.insert(10);
        h.insert(30);
        assertEquals(10, h.peek());
        assertEquals(10, h.extractMin());
        assertEquals(30, h.extractMin());
        assertEquals(50, h.extractMin());
        assertTrue(h.isEmpty());
    }

    @Test
    void urgentItemAddedLaterIsServedFirst() {
        MinHeap<Integer> h = new MinHeap<>();
        h.insert(40);
        h.insert(35);
        h.insert(5);
        assertEquals(5, h.extractMin());
    }

    @Test
    void handlesDuplicates() {
        MinHeap<Integer> h = new MinHeap<>();
        h.insert(4);
        h.insert(4);
        h.insert(2);
        assertEquals(2, h.extractMin());
        assertEquals(4, h.extractMin());
        assertEquals(4, h.extractMin());
    }

    @Test
    void manyItemsComeOutSorted() {
        MinHeap<Integer> h = new MinHeap<>();
        for (int i = 0; i < 100; i++) {
            h.insert((i * 37) % 100);
        }
        assertEquals(100, h.size());
        for (int expected = 0; expected < 100; expected++) {
            assertEquals(expected, h.extractMin());
        }
        assertTrue(h.isEmpty());
    }
}
