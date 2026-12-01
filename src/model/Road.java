package model;

public class Road {
    private int fromId;
    private int toId;
    private int minutes;      //the edge weight
    private boolean blocked;

    public Road(int fromId, int toId, int minutes) {
        this.fromId = fromId;
        this.toId = toId;
        this.minutes = minutes;
        this.blocked = false;
    }

    public int getFromId() { return fromId; }
    public int getToId() { return toId; }
    public int getMinutes() { return minutes; }
    public boolean isBlocked() { return blocked; }

    public void setMinutes(int minutes) { this.minutes = minutes; }
    public void setBlocked(boolean blocked) { this.blocked = blocked; }

    @Override
    public String toString() {
        return fromId + "-" + toId + " (" + minutes + " min)";
    }
}