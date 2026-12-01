package model;

public class Incident implements Comparable<Incident> {
    private String id;
    private IncidentType type;
    private int buildingId;
    private int urgency;      
    private int distance;     
    private int priority;     // W1*urgency + W2*distance lower first
    private int createdAt;    

    public Incident(String id, IncidentType type, int buildingId, int urgency, int distance, int priority, int createdAt) {
        this.id = id;
        this.type = type;
        this.buildingId = buildingId;
        this.urgency = urgency;
        this.distance = distance;
        this.priority = priority;
        this.createdAt = createdAt;
    }

    public String getId() { 
        return id; 
    }
    public IncidentType getType() { 
        return type; 
    }
    public int getBuildingId() { 
        return buildingId; 
    }
    public int getUrgency() { 
        return urgency; 
    }
    public int getDistance() { 
        return distance; 
    }
    public int getPriority() { 
        return priority; 
    }
    public int getCreatedAt() { 
        return createdAt; 
    }

    public void setDistance(int distance) { 
        this.distance = distance; 
    }
    public void setPriority(int priority) { 
        this.priority = priority; 
    }

    @Override
    public int compareTo(Incident other) {
        if (priority != other.priority) {
            return priority - other.priority;
        }
        return createdAt - other.createdAt; // two priorities are equal
    }

    @Override
    public String toString() {
        return id + " " + type + " @" + buildingId + " (P=" + priority + ")";
    }
}