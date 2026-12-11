package system;

public class SimClock {
    private int minutes;
    public SimClock() {
        minutes = 0;
    }
    public int now() {
        return minutes;
    }
    public boolean advance(int step) {
        if (step <= 0) {
            return false;
        }
        minutes += step;
        return true;
    }
}