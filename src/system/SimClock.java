package system;

public class SimClock {
    private int currentTime;
    public SimClock() {
        currentTime = 0;
    }
    public int now() {
        return currentTime;
    }
    public void advance(int minutes) {
        currentTime += minutes;
    }
    public int getCurrentTime() {
        return now();
    }
    public void tick() {
        advance(Config.TIME_STEP);
    }
    public void reset() {
        currentTime = 0;
    }
}