package model;

public class Shift implements Comparable<Shift> {
    private String vehicleId;
    private int start;   
    private int end;     

    public Shift(String vehicleId, int start, int end) {
        this.vehicleId = vehicleId;
        this.start = start;
        this.end = end;
    }

    public String getVehicleId() { 
        return vehicleId; 
    }
    public int getStart() { 
        return start; 
    }
    public int getEnd() { 
        return end; 
    }

    @Override
    public int compareTo(Shift other) {
        return end - other.end;
    }

    @Override
    public String toString() {
        return vehicleId + " [" + start + "-" + end + "]";
    }
}