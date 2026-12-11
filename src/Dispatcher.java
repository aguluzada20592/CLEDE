class Dispatcher {

    private final PackageTree packages = new PackageTree();
    private final VehicleList vehicles = new VehicleList();
    private final RoutineQueue routineQueue = new RoutineQueue();
    private final EmergencyHeap emergencyHeap = new EmergencyHeap();
    private final RequestRegistry requests = new RequestRegistry();
    private final CampusGraph graph = new CampusGraph();

    final AuditLog audit = new AuditLog();

    private long nextArrival = 1;

    private static class Assignment {
        final Request request;
        final Vehicle vehicle;
        final CampusGraph.Route route;

        Assignment(Request request, Vehicle vehicle,
                   CampusGraph.Route route) {
            this.request = request;
            this.vehicle = vehicle;
            this.route = route;
        }
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    private void validateId(String id) {
        require(id != null && id.matches("[A-Za-z0-9_-]+"),
                "Invalid ID: " + id);
    }

    private void requireInitialized() {
        require(graph.isFrozen(),
                "Initialize the campus map using INIT first.");
    }

    private void validateVertex(String id) {
        require(graph.containsVertex(id),
                "Unknown vertex: " + id);
    }

    String addVertex(String id) {
        validateId(id);

        require(!graph.isFrozen(),
                "The campus map is already initialized.");

        require(graph.addVertex(id),
                "Duplicate vertex: " + id);

        return "Vertex added: " + id;
    }

    String addRoad(String from, String to, int weight) {
        require(!graph.isFrozen(),
                "The campus map is already initialized.");

        validateVertex(from);
        validateVertex(to);

        require(weight >= 0, "Negative road weight.");
        require(!from.equals(to), "Self-loop roads are not allowed.");

        require(graph.addRoad(from, to, weight),
                "Duplicate or invalid road.");

        return "Road added: " + from + " - " + to
                + " cost=" + weight;
    }

    String initialize() {
        require(!graph.isFrozen(),
                "The campus map is already initialized.");

        require(graph.size() > 0,
                "Cannot initialize an empty campus map.");

        graph.freeze();

        return "Campus map initialized.";
    }

    String addVehicle(String id, String location,
                      String capability) {

        validateId(id);
        validateVertex(location);

        boolean routine;
        boolean emergency;

        switch (capability) {
            case "ROUTINE":
                routine = true;
                emergency = false;
                break;

            case "EMERGENCY":
                routine = false;
                emergency = true;
                break;

            case "BOTH":
                routine = true;
                emergency = true;
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid vehicle capability.");
        }

        Vehicle vehicle = new Vehicle(
                id, location, routine, emergency);

        require(vehicles.insert(vehicle),
                "Duplicate vehicle ID: " + id);

        return "Vehicle added: " + id;
    }

    String deleteVehicle(String id) {
        Vehicle vehicle = vehicles.find(id);

        require(vehicle != null, "Unknown vehicle: " + id);

        require(vehicle.state == VehicleState.AVAILABLE,
                "Cannot delete a busy vehicle.");

        require(vehicles.delete(id),
                "Vehicle deletion failed.");

        return "Vehicle deleted: " + id;
    }

    String addPackage(String id, String destination) {
        requireInitialized();
        validateId(id);
        validateVertex(destination);

        require(packages.insert(
                        new CampusPackage(id, destination)),
                "Duplicate package ID: " + id);

        return "Package added: " + id;
    }

    String deletePackage(String id) {
        require(packages.find(id) != null,
                "Unknown package: " + id);

        require(!requests.hasActivePackageReference(id),
                "Package is referenced by an active request.");

        require(packages.delete(id),
                "Package deletion failed.");

        return "Package deleted: " + id;
    }

    String showPackage(String id) {
        CampusPackage item = packages.find(id);

        require(item != null, "Unknown package: " + id);

        return "Package " + item.id
                + " destination=" + item.destination;
    }

    String addRoutine(String id, String packageId) {
        requireInitialized();
        validateId(id);

        require(requests.find(id) == null,
                "Duplicate request ID: " + id);

        CampusPackage item = packages.find(packageId);

        require(item != null,
                "Unknown package: " + packageId);

        Request request = new Request(
                id, item.destination, nextArrival,
                RequestType.ROUTINE, packageId, 0);

        require(routineQueue.enqueue(request),
                "Routine queue insertion failed.");

        requests.insert(request);
        nextArrival++;

        return "Routine request added: " + id;
    }

    String addEmergency(String id, String destination,
                        int urgency) {

        requireInitialized();
        validateId(id);
        validateVertex(destination);

        require(urgency >= 1 && urgency <= 5,
                "Urgency must be between 1 and 5.");

        require(requests.find(id) == null,
                "Duplicate request ID: " + id);

        Request request = new Request(
                id, destination, nextArrival,
                RequestType.EMERGENCY, null, urgency);

        require(emergencyHeap.insert(request),
                "Emergency heap insertion failed.");

        requests.insert(request);
        nextArrival++;

        return "Emergency request added: " + id;
    }

    private Assignment bestAssignment(
            Request request, Vehicle[] roster) {

        Assignment best = null;

        for (Vehicle vehicle : roster) {

            if (vehicle.state != VehicleState.AVAILABLE
                    || !vehicle.canHandle(request.type)) {
                continue;
            }

            CampusGraph.Route route = graph.route(
                    vehicle.location, request.destination);

            if (route == null) {
                continue;
            }

            if (best == null
                    || route.cost < best.route.cost
                    || (route.cost == best.route.cost
                    && vehicle.id.compareTo(best.vehicle.id) < 0)) {

                best = new Assignment(request, vehicle, route);
            }
        }

        return best;
    }

    private Assignment findAssignment(
            Request[] pending, Vehicle[] roster) {

        for (Request request : pending) {
            Assignment assignment = bestAssignment(request, roster);

            if (assignment != null) {
                return assignment;
            }
        }

        return null;
    }

    private Request removePending(Request request) {
        if (request.type == RequestType.EMERGENCY) {
            return emergencyHeap.remove(request.id);
        }

        return routineQueue.remove(request.id);
    }

    String dispatch() {
        requireInitialized();

        Vehicle[] roster = vehicles.toArray();

        Assignment assignment = findAssignment(
                emergencyHeap.toPriorityArray(), roster);

        if (assignment == null) {
            assignment = findAssignment(
                    routineQueue.toArray(), roster);
        }

        if (assignment == null) {
            return "No assignment possible.";
        }

        Request request = assignment.request;
        Vehicle vehicle = assignment.vehicle;

        require(vehicles.assign(vehicle.id, request.id),
                "Vehicle assignment failed.");

        removePending(request);

        request.state = RequestState.ASSIGNED;
        request.assignedVehicleId = vehicle.id;

        return "ASSIGNED " + request.id + " -> " + vehicle.id
                + " | route=" + assignment.route.path
                + " | cost=" + assignment.route.cost;
    }

    String complete(String id) {
        Request request = requests.find(id);

        require(request != null,
                "Unknown request: " + id);

        require(request.state == RequestState.ASSIGNED,
                "Only assigned requests can be completed.");

        Vehicle vehicle = vehicles.find(
                request.assignedVehicleId);

        require(vehicle != null
                        && vehicle.state == VehicleState.BUSY
                        && id.equals(vehicle.assignedRequestId),
                "Invalid vehicle assignment.");

        require(vehicles.release(
                        vehicle.id, request.destination),
                "Vehicle release failed.");

        request.state = RequestState.COMPLETED;

        return "COMPLETED " + id + " | vehicle=" + vehicle.id
                + " | location=" + vehicle.location;
    }

    String cancel(String id) {
        Request request = requests.find(id);

        require(request != null,
                "Unknown request: " + id);

        require(request.state == RequestState.PENDING,
                "Only pending requests can be cancelled.");

        require(removePending(request) != null,
                "Request is missing from the pending structure.");

        request.state = RequestState.CANCELLED;

        return "CANCELLED " + id;
    }

    private String formatRequest(Request request) {
        String result = "Request " + request.id
                + " | type=" + request.type
                + " | state=" + request.state
                + " | destination=" + request.destination
                + " | arrival=" + request.arrivalSequence;

        if (request.type == RequestType.EMERGENCY) {
            result += " | urgency=" + request.urgency;
        } else {
            result += " | package=" + request.packageId;
        }

        if (request.assignedVehicleId != null) {
            result += " | vehicle=" + request.assignedVehicleId;
        }

        return result;
    }

    String showRequest(String id) {
        Request request = requests.find(id);

        require(request != null,
                "Unknown request: " + id);

        return formatRequest(request);
    }

    String showRequests() {
        Request[] all = requests.toArray();

        if (all.length == 0) {
            return "No requests.";
        }

        StringBuilder result = new StringBuilder();

        for (Request request : all) {
            if (result.length() > 0) {
                result.append(System.lineSeparator());
            }

            result.append(formatRequest(request));
        }

        return result.toString();
    }

    private String formatVehicle(Vehicle vehicle) {
        String capability;

        if (vehicle.routineCapable && vehicle.emergencyCapable) {
            capability = "BOTH";
        } else if (vehicle.routineCapable) {
            capability = "ROUTINE";
        } else {
            capability = "EMERGENCY";
        }

        String result = "Vehicle " + vehicle.id
                + " | location=" + vehicle.location
                + " | state=" + vehicle.state
                + " | capability=" + capability;

        if (vehicle.assignedRequestId != null) {
            result += " | request=" + vehicle.assignedRequestId;
        }

        return result;
    }

    String showVehicle(String id) {
        Vehicle vehicle = vehicles.find(id);

        require(vehicle != null,
                "Unknown vehicle: " + id);

        return formatVehicle(vehicle);
    }

    String showVehicles() {
        Vehicle[] all = vehicles.toArray();

        if (all.length == 0) {
            return "No vehicles.";
        }

        StringBuilder result = new StringBuilder();

        for (Vehicle vehicle : all) {
            if (result.length() > 0) {
                result.append(System.lineSeparator());
            }

            result.append(formatVehicle(vehicle));
        }

        return result.toString();
    }

    String showPending() {
        StringBuilder result = new StringBuilder("EMERGENCIES:");

        Request[] emergencies = emergencyHeap.toPriorityArray();

        if (emergencies.length == 0) {
            result.append(" none");
        }

        for (Request request : emergencies) {
            result.append(System.lineSeparator());
            result.append(formatRequest(request));
        }

        result.append(System.lineSeparator());
        result.append("ROUTINES:");

        Request[] routines = routineQueue.toArray();

        if (routines.length == 0) {
            result.append(" none");
        }

        for (Request request : routines) {
            result.append(System.lineSeparator());
            result.append(formatRequest(request));
        }

        return result.toString();
    }

    String showRoute(String from, String to) {
        requireInitialized();

        validateVertex(from);
        validateVertex(to);

        CampusGraph.Route route = graph.route(from, to);

        if (route == null) {
            return "Unreachable: " + from + " -> " + to;
        }

        return "ROUTE " + route.path + " | cost=" + route.cost;
    }

    String closeRoad(String from, String to) {
        requireInitialized();

        require(graph.closeRoad(from, to),
                "Road does not exist or is already closed.");

        return "Road closed: " + from + " - " + to;
    }

    String reopenRoad(String from, String to) {
        requireInitialized();

        require(graph.reopenRoad(from, to),
                "Road does not exist or is already open.");

        return "Road reopened: " + from + " - " + to;
    }

    String showTree() {
        return "AVL | size=" + packages.size()
                + " | root=" + packages.rootId()
                + " | height=" + packages.height()
                + " | balanced=" + packages.isBalanced()
                + " | leftRotations=" + packages.getLeftRotations()
                + " | rightRotations=" + packages.getRightRotations();
    }
}
