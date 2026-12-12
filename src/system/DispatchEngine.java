package system;

import algorithms.IntervalScheduler;
import algorithms.Knapsack;
import java.io.IOException;
import model.Building;
import model.Incident;
import model.IncidentType;
import model.LogType;
import model.Parcel;
import model.ParcelStatus;
import model.Request;
import model.RequestType;
import model.Route;
import model.Shift;
import model.Student;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import structures.AVLTree;
import structures.Graph;
import structures.SinglyLinkedList;

public class DispatchEngine {

    // parts
    private StudentIndex students;
    private ParcelIndex parcels;
    private BuildingIndex buildings;
    private VehicleRoster roster;
    private AuditLog auditLog;
    private RequestQueue requests;
    private EmergencyDispatcher emergencies;
    private Graph graph;
    private Router router;
    private UndoManager undoManager;
    private SimClock clock;
    private AVLTree<String, Job> activeJobs; 

    //constructors 

    //Empty campus(for tests) 
    public DispatchEngine() {
        students = new StudentIndex();
        parcels = new ParcelIndex();
        buildings = new BuildingIndex();
        roster = new VehicleRoster();
        auditLog = new AuditLog();
        requests = new RequestQueue();
        emergencies = new EmergencyDispatcher();
        graph = new Graph();
        router = new Router(graph);
        undoManager = new UndoManager();
        clock = new SimClock();
        activeJobs = new AVLTree<>();
    }

    // campus loaded from the CSV files in dataFolder 
    public DispatchEngine(String dataFolder) {
        this();
        loadData(dataFolder);
    }

    private void loadData(String folder) {
        try {
            int b = DataLoader.loadBuildings(folder + "/buildings.csv", buildings, graph);
            int r = DataLoader.loadRoads(folder + "/roads.csv", graph);
            int v = DataLoader.loadVehicles(folder + "/vehicles.csv", roster);
            int s = DataLoader.loadStudents(folder + "/students.csv", students);
            int p = DataLoader.loadParcels(folder + "/parcels.csv", parcels);
            log(LogType.INFO, "Loaded " + b + " buildings, " + r + " roads, " + v + " vehicles, "
                    + s + " students, " + p + " parcels");
        } catch (IOException | RuntimeException e) {
            log(LogType.ERROR, "Could not load data from " + folder + ": " + e.getMessage());
        }
    }

    // Action methods 
  

    public boolean addStudent(String id, String name, int dormId) {
        if (isBlank(id) || students.findById(id) != null) {
            return fail("Student " + id + " already exists or has no id");
        }
        if (buildings.findById(dormId) == null) {
            return fail("Dorm " + dormId + " does not exist");
        }
        return run(new AddStudentCommand(students, new Student(id, name, dormId)), LogType.INFO);
    }

    public boolean addParcel(String id, String studentId, int weight, int volume, int priority) {
        if (isBlank(id) || parcels.findById(id) != null) {
            return fail("Parcel " + id + " already exists or has no id");
        }
        if (students.findById(studentId) == null) {
            return fail("Student " + studentId + " does not exist");
        }
        if (weight <= 0 || volume <= 0 || priority < 1 || priority > 10) {
            return fail("Parcel " + id + ": weight and volume must be > 0, priority 1-10");
        }
        Parcel parcel = new Parcel(id, studentId, weight, volume, priority, ParcelStatus.WAITING);
        return run(new AddParcelCommand(parcels, parcel), LogType.INFO);
    }

    public boolean addVehicle(String id, VehicleType type, int locationId) {
        int maxWeight = type == VehicleType.VAN ? Config.VAN_MAX_WEIGHT : 0;
        int maxVolume = type == VehicleType.VAN ? Config.VAN_MAX_VOLUME : 0;
        return addVehicle(id, type, locationId, maxWeight, maxVolume);
    }

    public boolean addVehicle(String id, VehicleType type, int locationId, int maxWeight, int maxVolume) {
        if (isBlank(id) || type == null || roster.findById(id) != null) {
            return fail("Vehicle " + id + " already exists or is missing data");
        }
        if (buildings.findById(locationId) == null) {
            return fail("Location " + locationId + " does not exist");
        }
        Vehicle vehicle = new Vehicle(id, type, VehicleStatus.AVAILABLE, locationId, maxWeight, maxVolume);
        return run(new AddVehicleCommand(roster, vehicle), LogType.INFO);
    }

    public boolean removeVehicle(String id) {
        if (roster.findById(id) == null) {
            return fail("Vehicle " + id + " does not exist");
        }
        if (activeJobs.contains(id)) {
            return fail("Vehicle " + id + " is on a job and cannot be removed");
        }
        return run(new RemoveVehicleCommand(roster, id), LogType.INFO);
    }

    public boolean setVehicleStatus(String id, VehicleStatus status) {
        if (roster.findById(id) == null || status == null) {
            return fail("Vehicle " + id + " does not exist");
        }
        if (activeJobs.contains(id)) {
            return fail("Vehicle " + id + " is on a job; its status changes when the job ends");
        }
        return run(new SetVehicleStatusCommand(roster, id, status), LogType.INFO);
    }

    public boolean submitRequest(String id, RequestType type, int buildingId, String parcelId) {
        if (isBlank(id) || type == null) {
            return fail("Request needs an id and a type");
        }
        if (buildings.findById(buildingId) == null) {
            return fail("Building " + buildingId + " does not exist");
        }
        if (type == RequestType.DELIVERY) {
            Parcel parcel = parcels.findById(parcelId);
            if (parcel == null || parcel.getStatus() != ParcelStatus.WAITING) {
                return fail("Parcel " + parcelId + " does not exist or is not waiting");
            }
        }
        Request request = new Request(id, type, buildingId, parcelId, clock.now());
        return run(new SubmitRequestCommand(requests, request), LogType.INFO);
    }

    // Gives the oldest request to the nearest free vehicle of the right type
    public Job processNextRequest() {
        Request request = requests.peek();
        if (request == null) {
            log(LogType.INFO, "No routine requests waiting");
            return null;
        }
        VehicleType type = vehicleTypeFor(request.getType());
        Job job = findNearest(type, false, request.getBuildingId(), request, null);
        if (job == null) {
            fail("No free " + type + " can reach building " + request.getBuildingId()
                    + " for request " + request.getId() + "; it stays in the queue");
            return null;
        }
        run(new AssignRequestCommand(requests, parcels, activeJobs, job), LogType.DISPATCH);
        logRoute(job);
        return job;
    }

    public boolean reportIncident(String id, IncidentType type, int buildingId, int urgency) {
        if (isBlank(id) || type == null) {
            return fail("Incident needs an id and a type");
        }
        if (buildings.findById(buildingId) == null) {
            return fail("Building " + buildingId + " does not exist");
        }
        if (urgency < 1 || urgency > 5) {
            return fail("Urgency must be 1 (critical) to 5 (low)");
        }
        // distance = minutes from the nearest vehicle of the right type 
        Job nearest = findNearest(vehicleTypeFor(type), true, buildingId, null, null);
        int distance = nearest == null ? 0 : nearest.getRoute().getTotalMinutes();
        if (nearest == null) {
            log(LogType.ERROR, "No " + vehicleTypeFor(type) + " can reach " + buildingId
                    + " right now; distance set to 0");
        }
        Incident incident = new Incident(id, type, buildingId, urgency, distance, 0, clock.now());
        return run(new ReportIncidentCommand(emergencies, incident), LogType.INFO);
    }

    public Job dispatchNextEmergency() {
        Incident incident = emergencies.peekNext();
        if (incident == null) {
            log(LogType.INFO, "No emergencies waiting");
            return null;
        }
        VehicleType type = vehicleTypeFor(incident.getType());
        int target = incident.getBuildingId();

        Job job = findNearest(type, false, target, null, incident);
        Job preempted = null;
        if (job == null) {
            job = findNearest(type, true, target, null, incident);
            if (job != null) {
                preempted = activeJobs.search(job.getVehicleId());
            }
        }
        if (job == null) {
            fail("No " + type + " can reach incident " + incident.getId() + "; it stays in the heap");
            return null;
        }

        run(new DispatchEmergencyCommand(emergencies, requests, parcels, activeJobs, job, preempted),
                LogType.DISPATCH);
        if (preempted != null) {
            log(LogType.DISPATCH, "Preempted " + job.getVehicleId() + ": "
                    + preempted.describeTask() + " went back into the request queue");
        }
        logRoute(job);
        return job;
    }

    public boolean blockRoad(int fromId, int toId) {
        if (graph.getMinutes(fromId, toId) <= 0) { // -1 if missing or already blocked
            return fail("Road " + fromId + "-" + toId + " does not exist or is already blocked");
        }
        run(new BlockRoadCommand(router, fromId, toId), LogType.ROUTE);
        rerouteActiveJobs();
        return true;
    }

    public boolean unblockRoad(int fromId, int toId) {
        if (!graph.isBlocked(fromId, toId)) {
            return fail("Road " + fromId + "-" + toId + " does not exist or is not blocked");
        }
        run(new UnblockRoadCommand(router, fromId, toId), LogType.ROUTE);
        rerouteActiveJobs();
        return true;
    }


    // Planning methods 

    // Greedy interval scheduling - separately for each vehicle
    public Shift[] planShifts(Shift[] candidates) {
        if (candidates == null) {
            return new Shift[0];
        }
        Shift[] result = new Shift[candidates.length];
        int count = 0;
        Vehicle[] vehicles = roster.findAll();
        for (int v = 0; v < vehicles.length; v++) {
            Shift[] chosen = IntervalScheduler.schedule(shiftsOf(candidates, vehicles[v].getId()));
            for (int i = 0; i < chosen.length; i++) {
                result[count++] = chosen[i];
            }
        }
        Shift[] planned = trim(result, count, new Shift[count]);
        log(LogType.INFO, "Planned " + planned.length + " of " + candidates.length + " shifts");
        return planned;
    }

    // Knapsack - the most valuable waiting parcels this van can carry
    public Parcel[] loadVan(String vehicleId) {
        Vehicle van = roster.findById(vehicleId);
        if (van == null || van.getType() != VehicleType.VAN) {
            fail(vehicleId + " is not a van");
            return new Parcel[0];
        }
        Parcel[] all = parcels.findAll();
        Parcel[] waiting = new Parcel[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i].getStatus() == ParcelStatus.WAITING) {
                waiting[count++] = all[i];
            }
        }
        int maxWeight = van.getMaxWeight() > 0 ? van.getMaxWeight() : Config.VAN_MAX_WEIGHT;
        int maxVolume = van.getMaxVolume() > 0 ? van.getMaxVolume() : Config.VAN_MAX_VOLUME;
        Parcel[] chosen = Knapsack.solve(trim(waiting, count, new Parcel[count]), maxWeight, maxVolume);
        log(LogType.INFO, "Load plan for " + vehicleId + ": " + chosen.length + " of " + count
                + " waiting parcels");
        return chosen;
    }

    public Building[] findBuildingsInRange(int lowId, int highId) {
        return buildings.findInRange(Math.min(lowId, highId), Math.max(lowId, highId));
    }

    // Control methods
  

    public void advanceTime() {
        advanceTime(Config.TIME_STEP);
    }

    // Moves the clock and finishes every job whose end time finished
    public void advanceTime(int minutes) {
        if (!clock.advance(minutes)) {
            fail("Time can only move forward");
            return;
        }
        log(LogType.INFO, "Time advanced by " + minutes + " min");
        Job[] jobs = getActiveJobs();
        for (int i = 0; i < jobs.length; i++) {
            if (jobs[i].getEndTime() <= clock.now()) {
                finishJob(jobs[i]);
            }
        }
    }

    public boolean undo() {
        Command command = undoManager.peekUndo();
        if (command == null) {
            log(LogType.UNDO, "Nothing to undo");
            return false;
        }
        undoManager.undo();
        log(LogType.UNDO, "Undo: " + command.describe());
        rerouteActiveJobs();
        return true;
    }

    public boolean redo() {
        Command command = undoManager.peekRedo();
        if (command == null) {
            log(LogType.UNDO, "Nothing to redo");
            return false;
        }
        undoManager.redo();
        log(LogType.UNDO, "Redo: " + command.describe());
        rerouteActiveJobs();
        return true;
    }

    public void log(LogType type, String message) {
        auditLog.add(clock.now(), type, message);
    }

    public StudentIndex getStudents() { return students; }
    public ParcelIndex getParcels() { return parcels; }
    public BuildingIndex getBuildings() { return buildings; }
    public VehicleRoster getRoster() { return roster; }
    public AuditLog getAuditLog() { return auditLog; }
    public RequestQueue getRequestQueue() { return requests; }
    public EmergencyDispatcher getEmergencyDispatcher() { return emergencies; }
    public Router getRouter() { return router; }
    public Graph getGraph() { return graph; }
    public UndoManager getUndoManager() { return undoManager; }
    public SimClock getClock() { return clock; }
    public int now() { return clock.now(); }

    public Job[] getActiveJobs() {
        SinglyLinkedList<Job> list = activeJobs.inOrder();
        Job[] result = new Job[list.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = list.removeFirst();
        }
        return result;
    }


    // Small private helpers


    // Runs a command through UndoManager and logs it.
    private boolean run(Command command, LogType type) {
        undoManager.run(command);
        log(type, command.describe());
        return true;
    }

    private boolean fail(String message) {
        log(LogType.ERROR, message);
        return false;
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }

    // which vehicle type handles a routine request 
    private static VehicleType vehicleTypeFor(RequestType type) {
        return type == RequestType.DELIVERY ? VehicleType.VAN : VehicleType.SECURITY;
    }

    private static VehicleType vehicleTypeFor(IncidentType type) {
        return type == IncidentType.MEDICAL ? VehicleType.AMBULANCE : VehicleType.SECURITY;
    }


    private Job findNearest(VehicleType type, boolean busyRoutine, int target,
                            Request request, Incident incident) {
        boolean distanceOnly = busyRoutine && request == null && incident == null;
        Vehicle[] vehicles = roster.findAll();
        Job best = null;
        for (int i = 0; i < vehicles.length; i++) {
            Vehicle v = vehicles[i];
            if (v.getType() != type || !isCandidate(v, busyRoutine, distanceOnly)) {
                continue;
            }
            Route route = router.route(v.getLocationId(), target);
            if (route != null && (best == null
                    || route.getTotalMinutes() < best.getRoute().getTotalMinutes())) {
                best = new Job(v, request, incident, target, clock.now(), route);
            }
        }
        return best;
    }

    private boolean isCandidate(Vehicle v, boolean busyRoutine, boolean distanceOnly) {
        if (distanceOnly) {
            return v.getStatus() != VehicleStatus.OFFLINE;
        }
        if (!busyRoutine) {
            return v.getStatus() == VehicleStatus.AVAILABLE;
        }
        Job current = activeJobs.search(v.getId());
        return v.getStatus() == VehicleStatus.BUSY && current != null && current.isRoutine();
    }

    // job done - the vehicle arrives and becomes free again
    private void finishJob(Job job) {
        Vehicle vehicle = job.getVehicle();
        activeJobs.delete(vehicle.getId());
        vehicle.setLocationId(job.getDestinationId());
        vehicle.setStatus(VehicleStatus.AVAILABLE);
        AssignRequestCommand.setParcelStatus(parcels, job, ParcelStatus.DELIVERED);
        log(LogType.DISPATCH, vehicle.getId() + " finished " + job.describeTask()
                + " at " + job.getDestinationId());
    }

    //Dijkstra -  after road changes, recalculate the route  
    private void rerouteActiveJobs() {
        Job[] jobs = getActiveJobs();
        for (int i = 0; i < jobs.length; i++) {
            Job job = jobs[i];
            Route fresh = router.route(job.getOriginId(), job.getDestinationId());
            if (fresh == null) {
                log(LogType.ERROR, job.getVehicleId() + " has no route to "
                        + job.getDestinationId() + " now; keeping the old route");
            } else if (fresh.getTotalMinutes() != job.getRoute().getTotalMinutes()) {
                job.setRoute(fresh);
                logRoute(job);
            }
        }
    }

    private void logRoute(Job job) {
        log(LogType.ROUTE, job.getVehicleId() + " route " + job.getRoute()
                + " (arrives at " + job.getEndTime() + ")");
    }

    private Shift[] shiftsOf(Shift[] all, String vehicleId) {
        Shift[] mine = new Shift[all.length];
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i] != null && vehicleId.equals(all[i].getVehicleId())) {
                mine[count++] = all[i];
            }
        }
        return trim(mine, count, new Shift[count]);
    }

    private static <T> T[] trim(T[] source, int count, T[] target) {
        for (int i = 0; i < count; i++) {
            target[i] = source[i];
        }
        return target;
    }
}