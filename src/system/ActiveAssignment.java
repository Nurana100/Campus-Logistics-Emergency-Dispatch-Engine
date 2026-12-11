package system;

import model.*;

public class ActiveAssignment {

    private Vehicle vehicle;
    private Request request;
    private Incident incident;
    private Route route;
    private int finishTime;

    public ActiveAssignment(Vehicle vehicle, Request request,
                            Incident incident, Route route,
                            int finishTime) {
        this.vehicle = vehicle;
        this.request = request;
        this.incident = incident;
        this.route = route;
        this.finishTime = finishTime;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Request getRequest() {
        return request;
    }

    public Incident getIncident() {
        return incident;
    }

    public Route getRoute() {
        return route;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public boolean isEmergency() {
        return incident != null;
    }

    public int getDestination() {
        if (isEmergency()) {
            return incident.getBuildingId();
        }

        return request.getBuildingId();
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }
}