package model;

public class Student {
    private String id;
    private String name;
    private int dormId;

    public Student(String id, String name, int dormId) {
        this.id = id;
        this.name = name;
        this.dormId = dormId;
    }

    public String getId() { 
        return id; 
    }
    public String getName() { 
        return name; 
    }
    public int getDormId() { 
        return dormId; 
    }

    @Override
    public String toString() {
        return id + " " + name + " (dorm: " + dormId + ")";
    }
}