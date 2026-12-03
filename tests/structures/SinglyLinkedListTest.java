package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SinglyLinkedListTest {

    @Test
    void newListIsEmpty() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }
    @Test
    void addLastKeepsOrder() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("V01");
        list.addLast("V02");
        list.addLast("V03");
        assertEquals("V01", list.get(0));
        assertEquals("V02", list.get(1));
        assertEquals("V03", list.get(2));
        assertEquals(3, list.size());
    }
    @Test
    void addFirstPutsItemAtFront() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addFirst("V02");
        list.addFirst("V01");
        assertEquals("V01", list.get(0));
        assertEquals("V02", list.get(1));
    }
    @Test
    void removeFirstReturnsItemsInOrder() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("V01");
        list.addLast("V02");
        assertEquals("V01", list.removeFirst());
        assertEquals("V02", list.removeFirst());
        assertTrue(list.isEmpty());
    }
    @Test
    void removeFirstOnEmptyListReturnsNull() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        assertNull(list.removeFirst());
        assertEquals(0, list.size());
    }
    @Test
    void listWorksAgainAfterBecomingEmpty() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("V01");
        list.removeFirst();
        list.addLast("V02");
        assertEquals("V02", list.get(0));
        assertEquals(1, list.size());
    }
    @Test
    void getWithInvalidIndexReturnsNull() {
        SinglyLinkedList<String> list = new SinglyLinkedList<>();
        list.addLast("V01");
        assertNull(list.get(-1));
        assertNull(list.get(1));
    }
}
