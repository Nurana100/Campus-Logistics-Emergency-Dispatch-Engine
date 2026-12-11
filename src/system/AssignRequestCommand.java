package system;

import model.Parcel;
import model.ParcelStatus;
import model.Request;
import model.Vehicle;
import model.VehicleStatus;
import structures.AVLTree;

public class AssignRequestCommand implements Command {

    private RequestQueue queue;
    private ParcelIndex parcels;
    private AVLTree<String, Job> jobs;
    private Job job;
    private VehicleStatus oldStatus;
    private ParcelStatus oldParcelStatus;

    public AssignRequestCommand(RequestQueue queue, ParcelIndex parcels,
                                AVLTree<String, Job> jobs, Job job) {
        this.queue = queue;
        this.parcels = parcels;
        this.jobs = jobs;
        this.job = job;
    }

    public void execute() {
        Vehicle vehicle = job.getVehicle();
        removeFromQueue(queue, job.getRequest());
        oldStatus = vehicle.getStatus();
        vehicle.setStatus(VehicleStatus.BUSY);
        jobs.insert(vehicle.getId(), job);
        oldParcelStatus = setParcelStatus(parcels, job, ParcelStatus.LOADED);
    }

    public void undo() {
        Vehicle vehicle = job.getVehicle();
        if (jobs.search(vehicle.getId()) == job) {
            jobs.delete(vehicle.getId());
        }
        vehicle.setStatus(oldStatus);
        vehicle.setLocationId(job.getOriginId());
        setParcelStatus(parcels, job, oldParcelStatus);
        addToFront(queue, job.getRequest());
    }

    public String describe() {
        return "Assign " + job.describeTask() + " to " + job.getVehicleId();
    }

    //small helpers, also used by DispatchEmergencyCommand 
    static void removeFromQueue(RequestQueue queue, Request request) {
        int n = queue.size();
        for (int i = 0; i < n; i++) {
            Request r = queue.next();
            if (r != request) {
                queue.submit(r);
            }
        }
    }
    static void addToFront(RequestQueue queue, Request request) {
        int n = queue.size();
        queue.submit(request);
        for (int i = 0; i < n; i++) {
            queue.submit(queue.next());
        }
    }
    static ParcelStatus setParcelStatus(ParcelIndex parcels, Job job, ParcelStatus status) {
        if (job == null || !job.isRoutine() || status == null) {
            return null;
        }
        Parcel parcel = parcels.findById(job.getRequest().getParcelId());
        if (parcel == null) {
            return null;
        }
        ParcelStatus old = parcel.getStatus();
        parcel.setStatus(status);
        return old;
    }
}