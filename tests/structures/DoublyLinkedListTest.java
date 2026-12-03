package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DoublyLinkedListTest {
    private String contents(DoublyLinkedList<String> list) {
        String result = "";
        DoublyLinkedList.Node<String> node = list.getFirstNode();
        while (node != null) {
            if (!result.isEmpty()) {
                result += " ";
            }
            result += node.getData();
            node = node.getNext();
        }
        return result;
    }

    @Test
    void newListIsEmpty(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertNull(list.getFirst());
        assertNull(list.getLast());
    }
    @Test
    void addFirstAndAddLastKeepOrder(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("V02");
        list.addLast("V03");
        list.addFirst("V01");
        assertEquals("V01 V02 V03", contents(list));
        assertEquals("V01", list.getFirst());
        assertEquals("V03", list.getLast());
        assertEquals(3, list.size());
    }
    @Test
    void removeFirstAndRemoveLast(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("V01");
        list.addLast("V02");
        list.addLast("V03");
        assertEquals("V01", list.removeFirst());
        assertEquals("V03", list.removeLast());
        assertEquals("V02", contents(list));
        assertEquals(1, list.size());
    }
    @Test
    void removeOnEmptyListReturnsNull(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        assertNull(list.removeFirst());
        assertNull(list.removeLast());
        assertNull(list.remove(null));
        assertEquals(0, list.size());
    }
    @Test
    void removeMiddleNode(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("V01");
        DoublyLinkedList.Node<String> middle = list.addLast("V02");
        list.addLast("V03");
        assertEquals("V02", list.remove(middle));
        assertEquals("V01 V03", contents(list));
        assertEquals(2, list.size());
    }
    @Test
    void removeFirstNodeByReference(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        DoublyLinkedList.Node<String> first = list.addLast("V01");
        list.addLast("V02");
        list.remove(first);
        assertEquals("V02", list.getFirst());
        assertEquals("V02", contents(list));
    }
    @Test
    void removeLastNodeByReference(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("V01");
        DoublyLinkedList.Node<String> last = list.addLast("V02");
        list.remove(last);
        assertEquals("V01", list.getLast());
        assertEquals("V01", contents(list));
    }
    @Test
    void removeOnlyNodeEmptiesList(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        DoublyLinkedList.Node<String> only = list.addLast("V01");
        list.remove(only);
        assertTrue(list.isEmpty());
        assertNull(list.getFirst());
        assertNull(list.getLast());
    }
    @Test
    void prevLinksAreCorrectAfterRemove(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        DoublyLinkedList.Node<String> a = list.addLast("V01");
        DoublyLinkedList.Node<String> b = list.addLast("V02");
        DoublyLinkedList.Node<String> c = list.addLast("V03");
        list.remove(b);
        assertEquals(a, c.getPrev());
        assertEquals(c, a.getNext());
    }
    @Test
    void listWorksAgainAfterBecomingEmpty(){
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("V01");
        list.removeLast();
        list.addLast("V02");
        list.addFirst("V01");
        assertEquals("V01 V02", contents(list));
        assertEquals(2, list.size());
    }
}