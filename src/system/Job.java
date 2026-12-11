package system;

import model.Incident;
import model.Request;
import model.Route;
import model.Vehicle;

public class Job {
    private Vehicle vehicle;
    private Request request;
    private Incident incident;
    private int originId;
    private int destinationId;
    private int startTime;
    private Route route;

    public Job(Vehicle vehicle, Request request, Incident incident,
               int destinationId, int startTime, Route route) {
        this.vehicle = vehicle;
        this.request = request;
        this.incident = incident;
        this.originId = vehicle.getLocationId();
        this.destinationId = destinationId;
        this.startTime = startTime;
        this.route = route;
    }
    public Vehicle getVehicle() { return vehicle; }
    public String getVehicleId() { return vehicle.getId(); }
    public Request getRequest() { return request; }
    public Incident getIncident() { return incident; }
    public boolean isRoutine() { return request != null; }
    public int getOriginId() { return originId; }
    public int getDestinationId() { return destinationId; }
    public int getStartTime() { return startTime; }
    public Route getRoute() { return route; }
    public int getEndTime() { return startTime + route.getTotalMinutes(); }

    public void setRoute(Route route) { this.route = route; }

    public String describeTask() {
        return isRoutine() ? "request " + request.getId() : "incident " + incident.getId();
    }

    @Override
    public String toString() {
        return getVehicleId() + " -> " + describeTask() + " at " + destinationId
                + " (ends at " + getEndTime() + ")";
    }
}