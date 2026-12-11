class RoutineQueue {

    private static class Node {
        Request data;
        Node next;

        Node(Request data) {
            this.data = data;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    int size() {
        return size;
    }

    boolean isEmpty() {
        return front == null;
    }

    boolean enqueue(Request request) {
        if (request == null
                || request.type != RequestType.ROUTINE
                || request.state != RequestState.PENDING
                || contains(request.id)) {
            return false;
        }

        Node node = new Node(request);

        if (rear == null) {
            front = node;
            rear = node;
        } else {
            rear.next = node;
            rear = node;
        }

        size++;
        return true;
    }

    Request peek() {
        return front == null ? null : front.data;
    }

    Request dequeue() {
        if (front == null) {
            return null;
        }

        Request request = front.data;
        front = front.next;

        if (front == null) {
            rear = null;
        }

        size--;
        return request;
    }

    boolean contains(String id) {
        Node current = front;

        while (current != null) {
            if (current.data.id.equals(id)) {
                return true;
            }
            current = current.next;
        }

        return false;
    }

    Request remove(String id) {
        Node current = front;
        Node previous = null;

        while (current != null) {

            if (current.data.id.equals(id)) {

                if (previous == null) {
                    front = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == rear) {
                    rear = previous;
                }

                size--;
                return current.data;
            }

            previous = current;
            current = current.next;
        }

        return null;
    }

    Request[] toArray() {
        Request[] result = new Request[size];
        Node current = front;
        int index = 0;

        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }

        return result;
    }
}
