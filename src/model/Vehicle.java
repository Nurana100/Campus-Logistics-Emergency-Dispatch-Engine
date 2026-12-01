package model;

public class Vehicle {
    private String id;
    private VehicleType type;
    private VehicleStatus status;
    private int locationId;   
    private int maxWeight;    
    private int maxVolume;    

    public Vehicle(String id, VehicleType type, VehicleStatus status, int locationId, int maxWeight, int maxVolume) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.locationId = locationId;
        this.maxWeight = maxWeight;
        this.maxVolume = maxVolume;
    }

    public String getId() { 
        return id; 
    }
    public VehicleType getType() { 
        return type; 
    }
    public VehicleStatus getStatus() { 
        return status; 
    }
    public int getLocationId() { 
        return locationId; 
    }
    public int getMaxWeight() { 
        return maxWeight; 
    }
    public int getMaxVolume() { 
        return maxVolume; 
    }

    public void setStatus(VehicleStatus status) { 
        this.status = status; 
    }
    public void setLocationId(int locationId) { 
        this.locationId = locationId; 
    }

    @Override
    public String toString() {
        return id + " " + type + " " + status + " @" + locationId;
    }
}