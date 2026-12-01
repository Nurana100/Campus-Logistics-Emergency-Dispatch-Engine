package model;

public class Request {
    private String id;
    private RequestType type;
    private int buildingId;    // where the job is
    private String parcelId;   // null for MAINTENANCE
    private int createdAt;     // simulated minutes

    public Request(String id, RequestType type, int buildingId, String parcelId, int createdAt) {
        this.id = id;
        this.type = type;
        this.buildingId = buildingId;
        this.parcelId = parcelId;
        this.createdAt = createdAt;
    }

    public String getId() { 
        return id; 
    }
    public RequestType getType() { 
        return type; 
    }
    public int getBuildingId() { 
        return buildingId; 
    }
    public String getParcelId() { 
        return parcelId; 
    }
    public int getCreatedAt() { 
        return createdAt; 
    }
    @Override
    public String toString() {
        return id + " " + type + " @" + buildingId;
    }
}