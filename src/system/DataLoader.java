package system;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import model.Building;
import model.Parcel;
import model.ParcelStatus;
import model.Student;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import structures.Graph;

public class DataLoader {

    public static int loadBuildings(String file, BuildingIndex index, Graph graph) throws IOException {
        int count = 0;
        try (BufferedReader reader = open(file)) {
            String[] p;
            while ((p = nextRow(reader)) != null) {
                Building building = new Building(Integer.parseInt(p[0]), p[1], p[2],
                        Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                if (index.add(building)) {
                    graph.addBuilding(building.getId());
                    count++;
                }
            }
        }
        return count;
    }

    public static int loadRoads(String file, Graph graph) throws IOException {
        int count = 0;
        try (BufferedReader reader = open(file)) {
            String[] p;
            while ((p = nextRow(reader)) != null) {
                if (graph.addRoad(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]))) {
                    count++;
                }
            }
        }
        return count;
    }

    public static int loadVehicles(String file, VehicleRoster roster) throws IOException {
        int count = 0;
        try (BufferedReader reader = open(file)) {
            String[] p;
            while ((p = nextRow(reader)) != null) {
                Vehicle vehicle = new Vehicle(p[0], VehicleType.valueOf(p[1]), VehicleStatus.valueOf(p[2]),
                        Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]));
                if (roster.add(vehicle)) {
                    count++;
                }
            }
        }
        return count;
    }

    public static int loadStudents(String file, StudentIndex index) throws IOException {
        int count = 0;
        try (BufferedReader reader = open(file)) {
            String[] p;
            while ((p = nextRow(reader)) != null) {
                if (index.add(new Student(p[0], p[1], Integer.parseInt(p[2])))) {
                    count++;
                }
            }
        }
        return count;
    }

    public static int loadParcels(String file, ParcelIndex index) throws IOException {
        int count = 0;
        try (BufferedReader reader = open(file)) {
            String[] p;
            while ((p = nextRow(reader)) != null) {
                Parcel parcel = new Parcel(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]),
                        Integer.parseInt(p[4]), ParcelStatus.valueOf(p[5]));
                if (index.add(parcel)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static BufferedReader open(String file) throws IOException {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        reader.readLine();
        return reader;
    }

    private static String[] nextRow(BufferedReader reader) throws IOException {
        String line = reader.readLine();
        while (line != null && line.trim().isEmpty()) {
            line = reader.readLine();
        }
        if (line == null) {
            return null;
        }
        return line.split(",");
    }
}