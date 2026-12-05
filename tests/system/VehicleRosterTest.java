package system;

import static org.junit.jupiter.api.Assertions.*;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import org.junit.jupiter.api.Test;

class VehicleRosterTest {
    private VehicleRoster makeRoster() {
        VehicleRoster roster = new VehicleRoster();
        roster.add(new Vehicle("V01", VehicleType.VAN, VehicleStatus.AVAILABLE, 301, 100, 50));
        roster.add(new Vehicle("V03", VehicleType.VAN, VehicleStatus.OFFLINE, 301, 100, 50));
        roster.add(new Vehicle("V04", VehicleType.SECURITY, VehicleStatus.AVAILABLE, 302, 0, 0));
        roster.add(new Vehicle("V06", VehicleType.AMBULANCE, VehicleStatus.BUSY, 303, 0, 0));
        roster.add(new Vehicle("V07", VehicleType.AMBULANCE, VehicleStatus.AVAILABLE, 303, 0, 0));
        return roster;
    }

    @Test
    void newRosterIsEmpty() {
        VehicleRoster roster = new VehicleRoster();
        assertEquals(0, roster.size());
        assertEquals(0, roster.findAll().length);
        assertNull(roster.findAvailable(VehicleType.VAN));
    }

    @Test
    void addAndFindById() {
        VehicleRoster roster = makeRoster();
        assertEquals(5, roster.size());
        assertEquals("V04", roster.findById("V04").getId());
        assertNull(roster.findById("V99"));
    }

    @Test
    void addRejectsDuplicateIdAndNull() {
        VehicleRoster roster = makeRoster();
        Vehicle copy = new Vehicle("V01", VehicleType.VAN, VehicleStatus.AVAILABLE, 301, 100, 50);
        assertFalse(roster.add(copy));
        assertFalse(roster.add(null));
        assertEquals(5, roster.size());
    }

    @Test
    void removeByIdReturnsTheVehicle() {
        VehicleRoster roster = makeRoster();
        Vehicle removed = roster.remove("V04");
        assertEquals("V04", removed.getId());
        assertNull(roster.findById("V04"));
        assertEquals(4, roster.size());
    }

    @Test
    void removeUnknownIdReturnsNull() {
        VehicleRoster roster = makeRoster();
        assertNull(roster.remove("V99"));
        assertEquals(5, roster.size());
    }

    @Test
    void findAvailableSkipsBusyVehicle() {
        VehicleRoster roster = makeRoster();
        assertEquals("V07", roster.findAvailable(VehicleType.AMBULANCE).getId());
    }

    @Test
    void findAvailableSkipsOfflineVehicle() {
        VehicleRoster roster = makeRoster();
        roster.remove("V01");
        assertNull(roster.findAvailable(VehicleType.VAN));
    }

    @Test
    void findAvailableReturnsNullWhenAllAreBusy() {
        VehicleRoster roster = makeRoster();
        roster.findById("V07").setStatus(VehicleStatus.BUSY);
        assertNull(roster.findAvailable(VehicleType.AMBULANCE));
    }

    @Test
    void findAvailableSeesStatusChanges() {
        VehicleRoster roster = makeRoster();
        roster.findById("V06").setStatus(VehicleStatus.AVAILABLE);
        assertEquals("V06", roster.findAvailable(VehicleType.AMBULANCE).getId());
    }

    @Test
    void findAllKeepsOrder() {
        VehicleRoster roster = makeRoster();
        roster.remove("V04");
        Vehicle[] all = roster.findAll();
        assertEquals(4, all.length);
        assertEquals("V01", all[0].getId());
        assertEquals("V03", all[1].getId());
        assertEquals("V06", all[2].getId());
        assertEquals("V07", all[3].getId());
    }
}