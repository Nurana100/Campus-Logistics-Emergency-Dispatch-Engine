package system;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import model.ParcelStatus;
import model.VehicleStatus;
import model.VehicleType;
import org.junit.jupiter.api.Test;
import structures.Graph;

class DataLoaderTest {

    @Test
    void loadBuildings() throws IOException {
        BuildingIndex index = new BuildingIndex();
        Graph graph = new Graph();
        assertEquals(14, DataLoader.loadBuildings("data/buildings.csv", index, graph));
        assertEquals("Library (L)", index.findById(106).getName());
        assertEquals(4, index.findInRange(200, 299).length);
        assertEquals(14, graph.size());
    }

    @Test
    void loadRoads() throws IOException {
        Graph graph = new Graph();
        DataLoader.loadBuildings("data/buildings.csv", new BuildingIndex(), graph);
        assertEquals(22, DataLoader.loadRoads("data/roads.csv", graph));
        assertEquals(2, graph.getMinutes(101, 106));
        assertEquals(2, graph.getMinutes(106, 101));
    }

    @Test
    void loadVehicles() throws IOException {
        VehicleRoster roster = new VehicleRoster();
        assertEquals(7, DataLoader.loadVehicles("data/vehicles.csv", roster));
        assertEquals(VehicleStatus.OFFLINE, roster.findById("V03").getStatus());
        assertEquals("V06", roster.findAvailable(VehicleType.AMBULANCE).getId());
    }

    @Test
    void loadStudents() throws IOException {
        StudentIndex index = new StudentIndex();
        assertEquals(10, DataLoader.loadStudents("data/students.csv", index));
        assertEquals("Aysel Mammadova", index.findById("S001").getName());
    }

    @Test
    void loadParcels() throws IOException {
        ParcelIndex index = new ParcelIndex();
        assertEquals(15, DataLoader.loadParcels("data/parcels.csv", index));
        assertEquals(10, index.findById("P009").getPriority());
        assertEquals(ParcelStatus.WAITING, index.findById("P001").getStatus());
    }

    @Test
    void missingFileThrows() {
        assertThrows(IOException.class,
                () -> DataLoader.loadStudents("data/missing.csv", new StudentIndex()));
    }
}