enum RequestType {
    ROUTINE, EMERGENCY
}

enum RequestState {
    PENDING, ASSIGNED, COMPLETED, CANCELLED
}

enum VehicleState {
    AVAILABLE, BUSY
}

class CampusPackage {
    final String id;
    final String destination;

    CampusPackage(String id, String destination) {
        this.id = id;
        this.destination = destination;
    }
}

class Vehicle {
    final String id;
    String location;
    final boolean routineCapable;
    final boolean emergencyCapable;
    VehicleState state = VehicleState.AVAILABLE;
    String assignedRequestId;

    Vehicle(String id, String location,
            boolean routineCapable, boolean emergencyCapable) {
        this.id = id;
        this.location = location;
        this.routineCapable = routineCapable;
        this.emergencyCapable = emergencyCapable;
    }

    boolean canHandle(RequestType type) {
        if (type == RequestType.ROUTINE) {
            return routineCapable;
        }
        return emergencyCapable;
    }
}

class Request {
    final String id;
    final String destination;
    final long arrivalSequence;
    final RequestType type;
    final String packageId;
    final int urgency;

    RequestState state = RequestState.PENDING;
    String assignedVehicleId;

    Request(String id, String destination,
            long arrivalSequence, RequestType type,
            String packageId, int urgency) {
        this.id = id;
        this.destination = destination;
        this.arrivalSequence = arrivalSequence;
        this.type = type;
        this.packageId = packageId;
        this.urgency = urgency;
    }
}
