package algorithms;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MergeSortTest {

    @Test
    public void testSort() {
        Integer[] items = {5, 2, 8, 1, 3};
        MergeSort.sort(items);
        assertArrayEquals(new Integer[]{1, 2, 3, 5, 8}, items);
    }

    @Test
    public void testEmptyArray() {
        Integer[] items = {};
        MergeSort.sort(items);
        assertEquals(0, items.length);
    }

    @Test
    public void testSingleElement() {
        Integer[] items = {7};
        MergeSort.sort(items);
        assertArrayEquals(new Integer[]{7}, items);
    }

    @Test
    public void testDuplicates() {
        Integer[] items = {4, 2, 4, 1, 2};
        MergeSort.sort(items);
        assertArrayEquals(new Integer[]{1, 2, 2, 4, 4}, items);
    }

    @Test
    public void testAlreadySorted() {
        Integer[] items = {1, 2, 3, 4, 5};
        MergeSort.sort(items);
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, items);
    }

    @Test
    public void testStrings() {
        String[] items = {"Charlie", "Alice", "Bob"};
        MergeSort.sort(items);
        assertArrayEquals(new String[]{"Alice", "Bob", "Charlie"}, items);
    }
}