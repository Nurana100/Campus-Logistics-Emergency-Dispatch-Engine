package system;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SimClockTest {

    @Test
    public void testInitialTime() {
        SimClock clock = new SimClock();
        assertEquals(0, clock.getCurrentTime());
    }

    @Test
    public void testTick() {
        SimClock clock = new SimClock();
        clock.tick();
        assertEquals(Config.TIME_STEP, clock.getCurrentTime());
    }

    @Test
    public void testMultipleTicks() {
        SimClock clock = new SimClock();
        clock.tick();
        clock.tick();
        clock.tick();
        assertEquals(3 * Config.TIME_STEP, clock.getCurrentTime());
    }

    @Test
    public void testReset() {
        SimClock clock = new SimClock();
        clock.tick();
        clock.tick();
        clock.reset();
        assertEquals(0, clock.getCurrentTime());
    }

    @Test
    public void testNow() {
        SimClock clock = new SimClock();
        assertEquals(0, clock.now());
        clock.tick();
        assertEquals(Config.TIME_STEP, clock.now());
    }

    @Test
    public void testAdvance() {
        SimClock clock = new SimClock();
        clock.advance(10);
        clock.advance(15);
        assertEquals(25, clock.now());
    }
}