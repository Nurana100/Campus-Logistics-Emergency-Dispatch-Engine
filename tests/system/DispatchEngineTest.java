package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Building;
import model.IncidentType;
import model.LogEntry;
import model.LogType;
import model.Parcel;
import model.ParcelStatus;
import model.RequestType;
import model.Shift;
import model.VehicleStatus;
import model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DispatchEngineTest {

    private DispatchEngine engine;
    @BeforeEach
    void setUp() {
        engine = new DispatchEngine();
        addBuilding(101, "Academic");
        addBuilding(201, "Dorms");
        addBuilding(301, "Services");
        engine.getGraph().addRoad(301, 101, 4);
        engine.getGraph().addRoad(101, 201, 3);
        engine.getGraph().addRoad(301, 201, 20);
        engine.addStudent("S001", "Aysel", 201);
        engine.addParcel("P001", "S001", 10, 5, 7);
    }

    private void addBuilding(int id, String zone) {
        engine.getBuildings().add(new Building(id, "B" + id, zone, 0, 0));
        engine.getGraph().addBuilding(id);
    }

    private LogEntry lastLog() {
        LogEntry[] all = engine.getAuditLog().findAll();
        return all[all.length - 1];
    }

    @Test
    void loadsSeedData() {
        DispatchEngine loaded = new DispatchEngine("data");
        assertTrue(loaded.getBuildings().size() > 0);
        assertTrue(loaded.getRoster().size() > 0);
        assertEquals(LogType.INFO, loaded.getAuditLog().findAll()[0].getType());
    }

    @Test
    void undoOnEmptyStackIsSafe() {
        DispatchEngine empty = new DispatchEngine();
        assertFalse(empty.undo());
        assertFalse(empty.redo());
        assertEquals(LogType.UNDO, empty.getAuditLog().findAll()[0].getType());
    }

    @Test
    void addVehicleUndoRedo() {
        assertTrue(engine.addVehicle("V01", VehicleType.VAN, 301));
        assertNotNull(engine.getRoster().findById("V01"));
        assertTrue(engine.undo());
        assertNull(engine.getRoster().findById("V01"));
        assertEquals(LogType.UNDO, lastLog().getType());
        assertTrue(engine.redo());
        assertNotNull(engine.getRoster().findById("V01"));
    }

    @Test
    void rejectsBadInputWithErrorLog() {
        assertFalse(engine.addStudent("S001", "Again", 201));
        assertEquals(LogType.ERROR, lastLog().getType());
        assertFalse(engine.addParcel("P009", "S999", 1, 1, 5));
        assertFalse(engine.reportIncident("E001", IncidentType.FIRE, 101, 9));
    }

    @Test
    void processRequestAssignsNearestVanAndUndoRestoresQueue() {
        engine.addVehicle("V01", VehicleType.VAN, 301);
        engine.submitRequest("R001", RequestType.DELIVERY, 201, "P001");

        Job job = engine.processNextRequest();
        assertNotNull(job);
        assertEquals(7, job.getRoute().getTotalMinutes()); // 301 -> 101 -> 201
        assertEquals(VehicleStatus.BUSY, engine.getRoster().findById("V01").getStatus());
        assertEquals(ParcelStatus.LOADED, engine.getParcels().findById("P001").getStatus());
        assertEquals(0, engine.getRequestQueue().size());

        engine.undo();
        assertEquals(1, engine.getRequestQueue().size());
        assertEquals(VehicleStatus.AVAILABLE, engine.getRoster().findById("V01").getStatus());
        assertEquals(ParcelStatus.WAITING, engine.getParcels().findById("P001").getStatus());
    }

    @Test
    void advanceTimeFinishesJobs() {
        engine.addVehicle("V01", VehicleType.VAN, 301);
        engine.submitRequest("R001", RequestType.DELIVERY, 201, "P001");
        engine.processNextRequest();

        engine.advanceTime(); // 5 min, job needs 7
        assertEquals(1, engine.getActiveJobs().length);
        engine.advanceTime(); // 10 min
        assertEquals(0, engine.getActiveJobs().length);
        assertEquals(201, engine.getRoster().findById("V01").getLocationId());
        assertEquals(ParcelStatus.DELIVERED, engine.getParcels().findById("P001").getStatus());
    }

    @Test
    void emergencyPreemptsBusySecurityVehicle() {
        engine.addVehicle("V04", VehicleType.SECURITY, 301);
        engine.submitRequest("R001", RequestType.MAINTENANCE, 101, null);
        engine.processNextRequest(); // V04 now busy on routine work

        engine.reportIncident("E001", IncidentType.FIRE, 201, 1);
        Job job = engine.dispatchNextEmergency();

        assertNotNull(job);
        assertFalse(job.isRoutine());
        assertEquals("V04", job.getVehicleId());
        assertEquals(1, engine.getRequestQueue().size());       // R001 re-queued
        assertTrue(engine.getEmergencyDispatcher().isEmpty());

        engine.undo();                                          // undo the dispatch
        assertEquals(0, engine.getRequestQueue().size());
        assertEquals(1, engine.getEmergencyDispatcher().size());
        assertTrue(engine.getActiveJobs()[0].isRoutine());
    }

    @Test
    void noVehicleMeansIncidentStaysInHeap() {
        engine.reportIncident("E001", IncidentType.MEDICAL, 201, 1);
        assertNull(engine.dispatchNextEmergency());
        assertEquals(1, engine.getEmergencyDispatcher().size());
        assertEquals(LogType.ERROR, lastLog().getType());
    }

    @Test
    void blockingRoadReroutesActiveJob() {
        engine.addVehicle("V01", VehicleType.VAN, 301);
        engine.submitRequest("R001", RequestType.DELIVERY, 201, "P001");
        Job job = engine.processNextRequest();
        assertEquals(7, job.getRoute().getTotalMinutes());

        assertTrue(engine.blockRoad(101, 201));
        assertEquals(20, job.getRoute().getTotalMinutes());      // dynamic update

        assertTrue(engine.undo());                               // unblock again
        assertEquals(7, job.getRoute().getTotalMinutes());
        assertFalse(engine.unblockRoad(101, 201));               // not blocked any more
    }

    @Test
    void planShiftsPerVehicle() {
        engine.addVehicle("V01", VehicleType.VAN, 301);
        engine.addVehicle("V02", VehicleType.VAN, 301);
        Shift[] candidates = {
            new Shift("V01", 0, 60), new Shift("V01", 30, 90), new Shift("V01", 60, 120),
            new Shift("V02", 0, 60)
        };
        assertEquals(3, engine.planShifts(candidates).length);
    }

    @Test
    void loadVanUsesKnapsack() {
        engine.addVehicle("V01", VehicleType.VAN, 301);
        engine.addParcel("P002", "S001", 95, 10, 3);
        Parcel[] chosen = engine.loadVan("V01");
        assertEquals(1, chosen.length);           // 10 + 95 kg is over 100
        assertEquals("P001", chosen[0].getId());  // priority 7 beats 3
        assertEquals(0, engine.loadVan("NOPE").length);
    }

    @Test
    void findBuildingsInRangeByZone() {
        assertEquals(1, engine.findBuildingsInRange(200, 299).length);
    }
}