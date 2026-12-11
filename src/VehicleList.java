class VehicleList {

    private static class Node {
        Vehicle data;
        Node next;

        Node(Vehicle data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    int size() {
        return size;
    }

    boolean isEmpty() {
        return head == null;
    }

    Vehicle find(String id) {
        Node current = head;

        while (current != null) {
            if (current.data.id.equals(id)) {
                return current.data;
            }
            current = current.next;
        }

        return null;
    }

    boolean insert(Vehicle vehicle) {
        if (vehicle == null || find(vehicle.id) != null) {
            return false;
        }

        Node node = new Node(vehicle);

        if (head == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            tail = node;
        }

        size++;
        return true;
    }

    boolean delete(String id) {
        Node current = head;
        Node previous = null;

        while (current != null) {
            if (current.data.id.equals(id)) {

                if (current.data.state == VehicleState.BUSY) {
                    return false;
                }

                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == tail) {
                    tail = previous;
                }

                size--;
                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }

    boolean assign(String vehicleId, String requestId) {
        Vehicle vehicle = find(vehicleId);

        if (vehicle == null
                || vehicle.state != VehicleState.AVAILABLE
                || requestId == null) {
            return false;
        }

        vehicle.state = VehicleState.BUSY;
        vehicle.assignedRequestId = requestId;
        return true;
    }

    boolean release(String vehicleId, String destination) {
        Vehicle vehicle = find(vehicleId);

        if (vehicle == null
                || vehicle.state != VehicleState.BUSY
                || destination == null) {
            return false;
        }

        vehicle.location = destination;
        vehicle.state = VehicleState.AVAILABLE;
        vehicle.assignedRequestId = null;
        return true;
    }

    Vehicle[] toArray() {
        Vehicle[] result = new Vehicle[size];
        Node current = head;
        int index = 0;

        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }

        return result;
    }
}
