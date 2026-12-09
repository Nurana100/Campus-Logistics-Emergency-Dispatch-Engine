package system;
public class SimClock {

    private int currentTime;
    public SimClock() {
        currentTime = 0;
    }
    public int getCurrentTime() {
        return currentTime;
    }
    public void tick() {
        currentTime += Config.TIME_STEP;
    }
    public void reset() {
        currentTime = 0;
    }
}