package system;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class SimClockTest {

    @Test
    void startsAtZero() {
        assertEquals(0, new SimClock().now());
    }

    @Test
    void advanceAddsMinutes() {
        SimClock clock = new SimClock();
        assertTrue(clock.advance(Config.TIME_STEP));
        assertTrue(clock.advance(7));
        assertEquals(12, clock.now());
    }

    @Test
    void zeroOrNegativeStepIsRejected() {
        SimClock clock = new SimClock();
        clock.advance(5);
        assertFalse(clock.advance(0));
        assertFalse(clock.advance(-3));
        assertEquals(5, clock.now());
    }
}