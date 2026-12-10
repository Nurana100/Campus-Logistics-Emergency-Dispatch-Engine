package system;

import model.Request;
import model.Vehicle;
import model.VehicleStatus;

public class AssignRequestCommand implements Command {
    private RequestQueue queue;
    private Vehicle vehicle;
    private Request request;
    private VehicleStatus previousStatus;

    public AssignRequestCommand(RequestQueue queue, Vehicle vehicle) {
        this.queue = queue;
        this.vehicle = vehicle;
    }
    @Override
    public void execute() {
        if (queue.isEmpty() ||
            vehicle.getStatus() != VehicleStatus.AVAILABLE) {
            throw new IllegalStateException("Cannot assign request");
        }
        previousStatus = vehicle.getStatus();
        request = queue.next();
        vehicle.setStatus(VehicleStatus.BUSY);
    }
    @Override
    public void undo() {
        vehicle.setStatus(previousStatus);
        int n = queue.size();
        queue.submit(request);
        for (int i = 0; i < n; i++) {
            queue.submit(queue.next());
        }
    }
    @Override
    public String describe() {
        return "Assign request " + request.getId()
                + " to vehicle " + vehicle.getId();
    }
}