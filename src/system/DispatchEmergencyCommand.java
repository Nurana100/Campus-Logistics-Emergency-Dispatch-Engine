package system;

import model.Incident;
import model.ParcelStatus;
import model.Vehicle;
import model.VehicleStatus;
import structures.AVLTree;

public class DispatchEmergencyCommand implements Command {
    private EmergencyDispatcher dispatcher;
    private RequestQueue queue;
    private ParcelIndex parcels;
    private AVLTree<String, Job> jobs;
    private Job job;
    private Job preempted;
    private VehicleStatus oldStatus;
    private ParcelStatus oldParcelStatus;
    public DispatchEmergencyCommand(EmergencyDispatcher dispatcher, RequestQueue queue,
                                    ParcelIndex parcels, AVLTree<String, Job> jobs,
                                    Job job, Job preempted) {
        this.dispatcher = dispatcher;
        this.queue = queue;
        this.parcels = parcels;
        this.jobs = jobs;
        this.job = job;
        this.preempted = preempted;
    }
    public void execute() {
        Vehicle vehicle = job.getVehicle();
        removeFromHeap(job.getIncident());
        if (preempted != null) {
            if (jobs.search(vehicle.getId()) == preempted) {
                jobs.delete(vehicle.getId());
            }
            queue.submit(preempted.getRequest());
            oldParcelStatus = AssignRequestCommand.setParcelStatus(parcels, preempted, ParcelStatus.WAITING);
        }

        oldStatus = vehicle.getStatus();
        vehicle.setStatus(VehicleStatus.BUSY);
        jobs.insert(vehicle.getId(), job);
    }
    public void undo() {
        Vehicle vehicle = job.getVehicle();
        if (jobs.search(vehicle.getId()) == job) {
            jobs.delete(vehicle.getId());
        }
        vehicle.setStatus(oldStatus);
        vehicle.setLocationId(job.getOriginId());

        if (preempted != null) {
            AssignRequestCommand.removeFromQueue(queue, preempted.getRequest());
            AssignRequestCommand.setParcelStatus(parcels, preempted, oldParcelStatus);
            jobs.insert(vehicle.getId(), preempted);
        }
        dispatcher.report(job.getIncident());
    }

    public String describe() {
        String text = "Dispatch " + job.getVehicleId() + " to " + job.describeTask();
        if (preempted != null) {
            text += " (preempted from " + preempted.describeTask() + ")";
        }
        return text;
    }
    public boolean isPreemption() {
        return preempted != null;
    }

    private void removeFromHeap(Incident incident) {
        if (dispatcher.peekNext() == incident) {
            dispatcher.dispatchNext();
            return;
        }
        int n = dispatcher.size();
        Incident[] keep = new Incident[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            Incident other = dispatcher.dispatchNext();
            if (other != incident) {
                keep[count] = other;
                count++;
            }
        }
        for (int i = 0; i < count; i++) {
            dispatcher.report(keep[i]);
        }
    }
}