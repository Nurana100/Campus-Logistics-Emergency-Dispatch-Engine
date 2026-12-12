package system;

import algorithms.Knapsack;
import model.Parcel;
import model.ParcelStatus;
import model.Vehicle;
import model.VehicleType;

public class LoadVanCommand implements Command {
    private ParcelIndex parcelIndex;
    private Vehicle vehicle;
    private Parcel[] selected;
    public LoadVanCommand(ParcelIndex parcelIndex, Vehicle vehicle) {
        this.parcelIndex = parcelIndex;
        this.vehicle = vehicle;
    }
    @Override
    public void execute() {
        if (vehicle.getType() != VehicleType.VAN) {
            throw new IllegalStateException("Vehicle is not a van");
        }

        Parcel[] all = parcelIndex.findAll();
        int count = 0;
        for (Parcel p : all) {
            if (p.getStatus() == ParcelStatus.WAITING) {
                count++;
            }
        }
        Parcel[] waiting = new Parcel[count];
        int i = 0;
        for (Parcel p : all) {
            if (p.getStatus() == ParcelStatus.WAITING) {
                waiting[i++] = p;
            }
        }
        selected = Knapsack.solve(waiting,
                vehicle.getMaxWeight(),
                vehicle.getMaxVolume());

        for (Parcel p : selected) {
            p.setStatus(ParcelStatus.LOADED);
        }
    }

    @Override
    public void undo() {
        for (Parcel p : selected) {
            p.setStatus(ParcelStatus.WAITING);
        }
    }

    @Override
    public String describe() {
        return "Load van " + vehicle.getId();
    }
    public Parcel[] getSelected() {
        return selected;
    }
}