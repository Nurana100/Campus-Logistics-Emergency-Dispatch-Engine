package system;

import model.Vehicle;

public class AddVehicleCommand implements Command {

    private VehicleRoster roster;
    private Vehicle vehicle;
    private boolean applied;

    public AddVehicleCommand(VehicleRoster roster, Vehicle vehicle) {
        this.roster = roster;
        this.vehicle = vehicle;
        this.applied = false;
    }

    public void execute() {
        applied = roster.add(vehicle);
    }

    public void undo() {
        if (applied) {
            roster.remove(vehicle.getId());
            applied = false;
        }
    }

    public String describe() {
        return "Add vehicle " + vehicle.getId();
    }

    public boolean wasApplied() {
        return applied;
    }
}