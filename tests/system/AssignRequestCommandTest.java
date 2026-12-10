package system;

import model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AssignRequestCommandTest {

    private Vehicle createVehicle() {
        return new Vehicle("V1", VehicleType.VAN, VehicleStatus.AVAILABLE, 101, 100, 50);
    }

    private Request createRequest(String id) {
        return new Request(id, RequestType.DELIVERY, 102, "P1", 0);
    }

    @Test
    public void testExecute() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        queue.submit(createRequest("R1"));
        AssignRequestCommand command = new AssignRequestCommand(queue, vehicle);
        command.execute();
        assertTrue(queue.isEmpty());
        assertEquals(VehicleStatus.BUSY, vehicle.getStatus());
    }

    @Test
    public void testUndo() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        Request request = createRequest("R1");
        queue.submit(request);
        AssignRequestCommand command =  new AssignRequestCommand(queue, vehicle);
        command.execute();
        command.undo();
        assertEquals(1, queue.size());
        assertEquals(request, queue.peek());
        assertEquals(VehicleStatus.AVAILABLE, vehicle.getStatus());
    }

    @Test
    public void testQueueOrder() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        Request r1 = createRequest("R1");
        Request r2 = createRequest("R2");
        Request r3 = createRequest("R3");
        queue.submit(r1);
        queue.submit(r2);
        queue.submit(r3);
        AssignRequestCommand command = new AssignRequestCommand(queue, vehicle);
        command.execute();
        command.undo();
        assertEquals(r1, queue.next());
        assertEquals(r2, queue.next());
        assertEquals(r3, queue.next());
    }

    @Test
    public void testEmptyQueue() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        AssignRequestCommand command = new AssignRequestCommand(queue, vehicle);
        assertThrows(IllegalStateException.class,command::execute);
    }

    @Test
    public void testBusyVehicle() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        queue.submit(createRequest("R1"));
        vehicle.setStatus(VehicleStatus.BUSY);
        AssignRequestCommand command = new AssignRequestCommand(queue, vehicle);
        assertThrows(IllegalStateException.class, command::execute);
        assertEquals(1, queue.size());
    }

    @Test
    public void testRedo() {
        RequestQueue queue = new RequestQueue();
        Vehicle vehicle = createVehicle();
        UndoManager manager = new UndoManager();
        queue.submit(createRequest("R1"));
        manager.run(new AssignRequestCommand(queue, vehicle));
        manager.undo();
        manager.redo();
        assertTrue(queue.isEmpty());
        assertEquals(VehicleStatus.BUSY, vehicle.getStatus());
    }
}