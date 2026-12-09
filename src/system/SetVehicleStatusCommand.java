package system;

import model.Vehicle;
import model.VehicleStatus;

public class SetVehicleStatusCommand implements Command {

    private VehicleRoster roster;
    private String vehicleId;
    private VehicleStatus newStatus;
    private VehicleStatus oldStatus;
    private boolean applied;

    public SetVehicleStatusCommand(VehicleRoster roster, String vehicleId, VehicleStatus newStatus) {
        this.roster = roster;
        this.vehicleId = vehicleId;
        this.newStatus = newStatus;
        this.applied = false;
    }

    public void execute() {
        Vehicle vehicle = roster.findById(vehicleId);
        if (vehicle == null) {
            applied = false;
            return;
        }
        oldStatus = vehicle.getStatus();
        vehicle.setStatus(newStatus);
        applied = true;
    }

    public void undo() {
        if (applied) {
            Vehicle vehicle = roster.findById(vehicleId);
            if (vehicle != null) {
                vehicle.setStatus(oldStatus);
            }
            applied = false;
        }
    }

    public String describe() {
        return "Set " + vehicleId + " to " + newStatus;
    }

    public boolean wasApplied() {
        return applied;
    }
}