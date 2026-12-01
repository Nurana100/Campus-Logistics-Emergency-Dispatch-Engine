package model;

public class Parcel {
    private String id;
    private String studentId;
    private int weight;    // kg
    private int volume;    // units
    private int priority;  // 1-10
    private ParcelStatus status;

    public Parcel(String id, String studentId, int weight, int volume, int priority, ParcelStatus status) {
        this.id = id;
        this.studentId = studentId;
        this.weight = weight;
        this.volume = volume;
        this.priority = priority;
        this.status = status;
    }

    public String getId() {
         return id; 
    }
    public String getStudentId() { 
        return studentId; 
    }
    public int getWeight() { 
        return weight;
    }
    public int getVolume() { 
        return volume;
    }
    public int getPriority() { 
        return priority; 
    }
    public ParcelStatus getStatus() { 
        return status; 
    }

    public void setStatus(ParcelStatus status) { 
        this.status = status; 
    }

    @Override
    public String toString() {
        return id + " for " + studentId + " [" + weight + "kg, " + volume + "u, p" + priority + ", " + status + "]";
    }
}