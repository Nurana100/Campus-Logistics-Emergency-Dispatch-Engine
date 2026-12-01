package model;

public class Building {
    private int id;        
    private String name;
    private String zone;
    private int x;         // position on the campus map for GUI
    private int y;

    public Building(int id, String name, String zone, int x, int y) {
        this.id = id;
        this.name = name;
        this.zone = zone;
        this.x = x;
        this.y = y;
    }

    public int getId() { 
        return id; 
    }
    public String getName() { 
        return name; 
    }
    public String getZone() { 
        return zone; 
    }
    public int getX() { 
        return x; 
    }
    public int getY() { 
        return y; 
    }
    @Override
    public String toString() {
        return id + " " + name + " (" + zone + ")";
    }
}