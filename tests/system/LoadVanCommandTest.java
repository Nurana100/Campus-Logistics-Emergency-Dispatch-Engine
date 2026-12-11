package system;

import model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoadVanCommandTest {

    private Vehicle createVan() {
        return new Vehicle("V1", VehicleType.VAN,
                VehicleStatus.AVAILABLE, 101, 100, 50);
    }

    private Parcel createParcel(String id, int weight,int volume, int priority) {
        return new Parcel(id, "S1", weight, volume, priority, ParcelStatus.WAITING);
    }

    @Test
    public void testOptimalLoading() {
        ParcelIndex index = new ParcelIndex();

        Parcel p1 = createParcel("P1", 60, 30, 10);
        Parcel p2 = createParcel("P2", 50, 25, 7);
        Parcel p3 = createParcel("P3", 50, 25, 8);
        index.add(p1);
        index.add(p2);
        index.add(p3);
        LoadVanCommand command = new LoadVanCommand(index, createVan());
        command.execute();
        assertEquals(2, command.getSelected().length);
        assertEquals(ParcelStatus.WAITING, p1.getStatus());
        assertEquals(ParcelStatus.LOADED, p2.getStatus());
        assertEquals(ParcelStatus.LOADED, p3.getStatus());
    }

    @Test
    public void testUndoRedo() {
        ParcelIndex index = new ParcelIndex();
        Parcel p1 = createParcel("P1", 20, 10, 5);

        index.add(p1);

        UndoManager manager = new UndoManager();

        manager.run(new LoadVanCommand(index, createVan()));
        assertEquals(ParcelStatus.LOADED, p1.getStatus());

        manager.undo();
        assertEquals(ParcelStatus.WAITING, p1.getStatus());

        manager.redo();
        assertEquals(ParcelStatus.LOADED, p1.getStatus());
    }

    @Test
    public void testIgnoreNonWaitingParcels() {
        ParcelIndex index = new ParcelIndex();
        Parcel p1 = createParcel("P1", 20, 10, 5);
        Parcel p2 = createParcel("P2", 20, 10, 8);
        p2.setStatus(ParcelStatus.DELIVERED);
        index.add(p1);
        index.add(p2);
        LoadVanCommand command = new LoadVanCommand(index, createVan());
        command.execute();
        assertEquals(1, command.getSelected().length);
        assertEquals(ParcelStatus.LOADED, p1.getStatus());
        assertEquals(ParcelStatus.DELIVERED, p2.getStatus());
    }

    @Test
    public void testInvalidVehicle() {
        ParcelIndex index = new ParcelIndex();
        Vehicle vehicle = new Vehicle("V2", VehicleType.AMBULANCE,
                VehicleStatus.AVAILABLE, 101, 100, 50);

        LoadVanCommand command = new LoadVanCommand(index, vehicle);
        assertThrows(IllegalStateException.class, command::execute);
    }
}