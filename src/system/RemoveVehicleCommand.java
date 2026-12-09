package system;

import model.Vehicle;

public class RemoveVehicleCommand implements Command {

    private VehicleRoster roster;
    private String vehicleId;
    private Vehicle removed;
    private boolean applied;

    public RemoveVehicleCommand(VehicleRoster roster, String vehicleId) {
        this.roster = roster;
        this.vehicleId = vehicleId;
        this.applied = false;
    }

    public void execute() {
        removed = roster.remove(vehicleId);
        applied = removed != null;
    }

    public void undo() {
        if (applied) {
            roster.add(removed);
            applied = false;
        }
    }

    public String describe() {
        return "Remove vehicle " + vehicleId;
    }

    public boolean wasApplied() {
        return applied;
    }
}