package system;

import static org.junit.jupiter.api.Assertions.*;

import model.Parcel;
import model.ParcelStatus;
import model.Request;
import model.RequestType;
import model.Route;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import structures.AVLTree;

public class AssignRequestCommandTest {

    private RequestQueue queue;
    private ParcelIndex parcels;
    private AVLTree<String, Job> jobs;
    private Vehicle vehicle;
    private Request request;
    private AssignRequestCommand command;

    @BeforeEach
    void setUp() {
        queue = new RequestQueue();
        parcels = new ParcelIndex();
        jobs = new AVLTree<>();
        vehicle = new Vehicle("V1", VehicleType.VAN, VehicleStatus.AVAILABLE, 101, 100, 50);
        parcels.add(new Parcel("P1", "S001", 10, 5, 7, ParcelStatus.WAITING));
        request = new Request("R1", RequestType.DELIVERY, 102, "P1", 0);
        queue.submit(request);

        Route route = new Route(new int[] {101, 102}, 4);
        Job job = new Job(vehicle, request, null, 102, 0, route);
        command = new AssignRequestCommand(queue, parcels, jobs, job);
    }

    @Test
    void testExecute() {
        command.execute();
        assertTrue(queue.isEmpty());
        assertEquals(VehicleStatus.BUSY, vehicle.getStatus());
        assertTrue(jobs.contains("V1"));
        assertEquals(ParcelStatus.LOADED, parcels.findById("P1").getStatus());
    }

    @Test
    void testUndo() {
        command.execute();
        command.undo();
        assertEquals(1, queue.size());
        assertSame(request, queue.peek());
        assertEquals(VehicleStatus.AVAILABLE, vehicle.getStatus());
        assertFalse(jobs.contains("V1"));
        assertEquals(ParcelStatus.WAITING, parcels.findById("P1").getStatus());
    }

    @Test
    void testUndoPutsRequestBackAtFront() {
        Request later = new Request("R2", RequestType.DELIVERY, 102, null, 5);
        queue.submit(later);
        command.execute();
        assertSame(later, queue.peek());

        command.undo();
        assertEquals(2, queue.size());
        assertSame(request, queue.next()); // R1 is first again
        assertSame(later, queue.next());
    }

    @Test
    void testRedo() {
        command.execute();
        command.undo();
        command.execute();
        assertTrue(queue.isEmpty());
        assertEquals(VehicleStatus.BUSY, vehicle.getStatus());
        assertTrue(jobs.contains("V1"));
    }

    @Test
    void testUndoAfterJobFinishedMovesVehicleBack() {
        command.execute();
        vehicle.setLocationId(102); // as if the job finished
        command.undo();
        assertEquals(101, vehicle.getLocationId());
    }

    @Test
    void testDescribe() {
        assertEquals("Assign request R1 to V1", command.describe());
    }
}