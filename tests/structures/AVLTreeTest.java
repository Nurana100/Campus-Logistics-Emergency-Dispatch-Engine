package structures;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AVLTreeTest {

    private String contents(SinglyLinkedList<String> list) {
        String result = "";
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                result += " ";
            }
            result += list.get(i);
        }
        return result;
    }

    private AVLTree<Integer, String> makeTree() {
        AVLTree<Integer, String> tree = new AVLTree<>();
        tree.insert(40, "D");
        tree.insert(20, "B");
        tree.insert(60, "F");
        tree.insert(10, "A");
        tree.insert(30, "C");
        tree.insert(50, "E");
        tree.insert(70, "G");
        return tree;
    }

    @Test
    void insertAndSearch() {
        AVLTree<Integer, String> tree = makeTree();
        assertEquals(7, tree.size());
        assertEquals("E", tree.search(50));
        assertTrue(tree.contains(10));
        assertFalse(tree.contains(99));
        assertNull(tree.search(99));
    }

    @Test
    void insertRejectsDuplicateAndNull() {
        AVLTree<Integer, String> tree = makeTree();
        assertFalse(tree.insert(40, "X"));
        assertFalse(tree.insert(null, "X"));
        assertEquals(7, tree.size());
        assertEquals("D", tree.search(40));
    }

    @Test
    void sortedInsertStaysBalanced() {
        AVLTree<String, String> tree = new AVLTree<>();
        for (int i = 1; i <= 100; i++) {
            String id = "S" + String.format("%03d", i);
            tree.insert(id, id);
        }
        assertEquals(100, tree.size());
        assertTrue(tree.height() <= 8);
    }

    @Test
    void reverseSortedInsertStaysBalanced() {
        AVLTree<Integer, Integer> tree = new AVLTree<>();
        for (int i = 100; i >= 1; i--) {
            tree.insert(i, i);
        }
        assertTrue(tree.height() <= 8);
    }

    @Test
    void leftRightZigZagIsRebalanced() {
        AVLTree<Integer, String> tree = new AVLTree<>();
        tree.insert(30, "C");
        tree.insert(10, "A");
        tree.insert(20, "B");
        assertEquals(2, tree.height());
        assertEquals("A B C", contents(tree.inOrder()));
    }

    @Test
    void rightLeftZigZagIsRebalanced() {
        AVLTree<Integer, String> tree = new AVLTree<>();
        tree.insert(10, "A");
        tree.insert(30, "C");
        tree.insert(20, "B");
        assertEquals(2, tree.height());
        assertEquals("A B C", contents(tree.inOrder()));
    }

    @Test
    void deleteLeaf() {
        AVLTree<Integer, String> tree = makeTree();
        assertEquals("A", tree.delete(10));
        assertNull(tree.search(10));
        assertEquals("B C D E F G", contents(tree.inOrder()));
        assertEquals(6, tree.size());
    }

    @Test
    void deleteNodeWithOneChild() {
        AVLTree<Integer, String> tree = makeTree();
        tree.delete(10);
        assertEquals("B", tree.delete(20));
        assertEquals("C D E F G", contents(tree.inOrder()));
    }

    @Test
    void deleteNodeWithTwoChildren() {
        AVLTree<Integer, String> tree = makeTree();
        assertEquals("D", tree.delete(40));
        assertNull(tree.search(40));
        assertEquals("A B C E F G", contents(tree.inOrder()));
        assertEquals("E", tree.search(50));
    }

    @Test
    void deleteMissingKeyReturnsNull() {
        AVLTree<Integer, String> tree = makeTree();
        assertNull(tree.delete(99));
        assertNull(tree.delete(null));
        assertEquals(7, tree.size());
    }

    @Test
    void deleteKeepsTreeBalanced() {
        AVLTree<Integer, Integer> tree = new AVLTree<>();
        for (int i = 1; i <= 100; i++) {
            tree.insert(i, i);
        }
        for (int i = 1; i <= 50; i++) {
            tree.delete(i);
        }
        assertEquals(50, tree.size());
        assertTrue(tree.height() <= 7);
    }

    @Test
    void rangeSearchFindsAllDorms() {
        AVLTree<Integer, String> tree = new AVLTree<>();
        int[] ids = {101, 102, 103, 104, 105, 106, 201, 202, 203, 204, 301, 302, 303, 304};
        for (int id : ids) {
            tree.insert(id, "B" + id);
        }
        assertEquals("B201 B202 B203 B204", contents(tree.rangeSearch(200, 299)));
    }
}