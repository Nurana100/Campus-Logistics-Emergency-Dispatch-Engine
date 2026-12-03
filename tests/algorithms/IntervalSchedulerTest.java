package algorithms;

import model.Shift;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class IntervalSchedulerTest {

    @Test
    public void testNonOverlappingShifts() {
        Shift s1 = new Shift("V01", 0, 60);
        Shift s2 = new Shift("V01", 60, 120);
        Shift s3 = new Shift("V01", 120, 180);

        Shift[] result = IntervalScheduler.schedule(new Shift[]{s1, s2, s3});
        assertArrayEquals(new Shift[]{s1, s2, s3}, result);
    }

    @Test
    public void testOverlappingShifts() {
        Shift s1 = new Shift("V01", 0, 60);
        Shift s2 = new Shift("V01", 30, 90);
        Shift s3 = new Shift("V01", 60, 120);

        Shift[] result = IntervalScheduler.schedule(new Shift[]{s1, s2, s3});
        assertArrayEquals(new Shift[]{s1, s3}, result);
    }

    @Test
    public void testUnsortedShifts() {
        Shift s1 = new Shift("V01", 120, 180);
        Shift s2 = new Shift("V01", 0, 60);
        Shift s3 = new Shift("V01", 60, 120);

        Shift[] result = IntervalScheduler.schedule(new Shift[]{s1, s2, s3});
        assertArrayEquals(new Shift[]{s2, s3, s1}, result);
    }

    @Test
    public void testEmptyArray() {
        Shift[] result = IntervalScheduler.schedule(new Shift[]{});
        assertEquals(0, result.length);
    }

    @Test
    public void testSingleShift() {
        Shift s1 = new Shift("V01", 0, 60);

        Shift[] result = IntervalScheduler.schedule(new Shift[]{s1});
        assertArrayEquals(new Shift[]{s1}, result);
    }

    @Test
    public void testGreedySelection() {
        Shift s1 = new Shift("V01", 0, 180);
        Shift s2 = new Shift("V01", 0, 60);
        Shift s3 = new Shift("V01", 60, 120);
        Shift s4 = new Shift("V01", 120, 180);

        Shift[] result = IntervalScheduler.schedule(new Shift[]{s1, s2, s3, s4});
        assertArrayEquals(new Shift[]{s2, s3, s4}, result);
    }
}