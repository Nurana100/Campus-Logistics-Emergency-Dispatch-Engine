package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Parcel;
import model.ParcelStatus;
import model.Student;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import org.junit.jupiter.api.Test;

class EntityCommandsTest {

    private Parcel parcel(String id) {
        return new Parcel(id, "S001", 10, 5, 7, ParcelStatus.WAITING);
    }

    private Vehicle van(String id) {
        return new Vehicle(id, VehicleType.VAN, VehicleStatus.AVAILABLE, 301, 100, 50);
    }

    private VehicleRoster rosterWithSecurity() {
        VehicleRoster roster = new VehicleRoster();
        roster.add(new Vehicle("V04", VehicleType.SECURITY, VehicleStatus.AVAILABLE, 302, 0, 0));
        return roster;
    }

    @Test
    void addStudent() {
        StudentIndex index = new StudentIndex();
        AddStudentCommand cmd = new AddStudentCommand(index, new Student("S001", "Aysel Mammadova", 201));
        cmd.execute();
        assertTrue(cmd.wasApplied());
        assertNotNull(index.findById("S001"));
        cmd.undo();
        assertNull(index.findById("S001"));
    }

    @Test
    void addStudentDuplicate() {
        StudentIndex index = new StudentIndex();
        index.add(new Student("S001", "Aysel Mammadova", 201));
        AddStudentCommand cmd = new AddStudentCommand(index, new Student("S001", "Someone Else", 202));
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertEquals("Aysel Mammadova", index.findById("S001").getName());
    }

    @Test
    void addStudentUndoRedo() {
        StudentIndex index = new StudentIndex();
        UndoManager manager = new UndoManager();
        manager.run(new AddStudentCommand(index, new Student("S001", "Aysel Mammadova", 201)));
        assertEquals(1, index.size());
        manager.undo();
        assertEquals(0, index.size());
        manager.redo();
        assertEquals(1, index.size());
    }

    @Test
    void addParcel() {
        ParcelIndex index = new ParcelIndex();
        AddParcelCommand cmd = new AddParcelCommand(index, parcel("P001"));
        cmd.execute();
        assertNotNull(index.findById("P001"));
        cmd.undo();
        assertNull(index.findById("P001"));
    }

    @Test
    void addParcelDuplicate() {
        ParcelIndex index = new ParcelIndex();
        Parcel original = parcel("P001");
        index.add(original);
        AddParcelCommand cmd = new AddParcelCommand(index, parcel("P001"));
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertSame(original, index.findById("P001"));
    }

    @Test
    void addVehicle() {
        VehicleRoster roster = new VehicleRoster();
        AddVehicleCommand cmd = new AddVehicleCommand(roster, van("V08"));
        cmd.execute();
        assertNotNull(roster.findById("V08"));
        cmd.undo();
        assertNull(roster.findById("V08"));
    }

    @Test
    void addVehicleDuplicate() {
        VehicleRoster roster = new VehicleRoster();
        Vehicle original = van("V01");
        roster.add(original);
        AddVehicleCommand cmd = new AddVehicleCommand(roster, van("V01"));
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertSame(original, roster.findById("V01"));
    }

    @Test
    void removeVehicle() {
        VehicleRoster roster = new VehicleRoster();
        Vehicle ambulance = new Vehicle("V06", VehicleType.AMBULANCE, VehicleStatus.AVAILABLE, 303, 0, 0);
        roster.add(ambulance);
        RemoveVehicleCommand cmd = new RemoveVehicleCommand(roster, "V06");
        cmd.execute();
        assertNull(roster.findById("V06"));
        cmd.undo();
        assertSame(ambulance, roster.findById("V06"));
    }

    @Test
    void removeMissingVehicle() {
        VehicleRoster roster = new VehicleRoster();
        RemoveVehicleCommand cmd = new RemoveVehicleCommand(roster, "V99");
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertEquals(0, roster.size());
    }

    @Test
    void removeVehicleRedo() {
        VehicleRoster roster = new VehicleRoster();
        roster.add(new Vehicle("V06", VehicleType.AMBULANCE, VehicleStatus.AVAILABLE, 303, 0, 0));
        UndoManager manager = new UndoManager();
        manager.run(new RemoveVehicleCommand(roster, "V06"));
        manager.undo();
        assertNotNull(roster.findById("V06"));
        manager.redo();
        assertNull(roster.findById("V06"));
    }

    @Test
    void setStatus() {
        VehicleRoster roster = rosterWithSecurity();
        SetVehicleStatusCommand cmd = new SetVehicleStatusCommand(roster, "V04", VehicleStatus.OFFLINE);
        cmd.execute();
        assertEquals(VehicleStatus.OFFLINE, roster.findById("V04").getStatus());
        assertNull(roster.findAvailable(VehicleType.SECURITY));
        cmd.undo();
        assertEquals(VehicleStatus.AVAILABLE, roster.findById("V04").getStatus());
        assertNotNull(roster.findAvailable(VehicleType.SECURITY));
    }

    @Test
    void setStatusMissingVehicle() {
        VehicleRoster roster = rosterWithSecurity();
        SetVehicleStatusCommand cmd = new SetVehicleStatusCommand(roster, "V99", VehicleStatus.OFFLINE);
        cmd.execute();
        assertFalse(cmd.wasApplied());
        cmd.undo();
        assertEquals(VehicleStatus.AVAILABLE, roster.findById("V04").getStatus());
    }

    @Test
    void setStatusUndoRedo() {
        VehicleRoster roster = rosterWithSecurity();
        UndoManager manager = new UndoManager();
        manager.run(new SetVehicleStatusCommand(roster, "V04", VehicleStatus.BUSY));
        manager.undo();
        assertEquals(VehicleStatus.AVAILABLE, roster.findById("V04").getStatus());
        manager.redo();
        assertEquals(VehicleStatus.BUSY, roster.findById("V04").getStatus());
    }

    @Test
    void describe() {
        assertEquals("Add student S001",
                new AddStudentCommand(new StudentIndex(), new Student("S001", "Aysel Mammadova", 201)).describe());
        assertEquals("Set V04 to OFFLINE",
                new SetVehicleStatusCommand(rosterWithSecurity(), "V04", VehicleStatus.OFFLINE).describe());
    }
}