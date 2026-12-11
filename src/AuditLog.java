class AuditLog {

    static class Entry {
        final long eventNumber;
        final String description;

        Entry(long eventNumber, String description) {
            this.eventNumber = eventNumber;
            this.description = description;
        }

        @Override
        public String toString() {
            return eventNumber + " | " + description;
        }
    }

    private static class Node {
        final Entry data;
        Node previous;
        Node next;

        Node(Entry data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;
    private long nextEventNumber = 1;

    int size() {
        return size;
    }

    boolean isEmpty() {
        return head == null;
    }

    void append(String description) {
        Entry entry = new Entry(
                nextEventNumber++, description);

        Node node = new Node(entry);

        if (head == null) {
            head = node;
            tail = node;
        } else {
            node.previous = tail;
            tail.next = node;
            tail = node;
        }

        size++;
    }

    Entry[] toArray() {
        Entry[] result = new Entry[size];
        Node current = head;
        int index = 0;

        while (current != null) {
            result[index++] = current.data;
            current = current.next;
        }

        return result;
    }

    Entry[] toReverseArray() {
        Entry[] result = new Entry[size];
        Node current = tail;
        int index = 0;

        while (current != null) {
            result[index++] = current.data;
            current = current.previous;
        }

        return result;
    }

    String display() {
        if (isEmpty()) {
            return "Audit log is empty.";
        }

        StringBuilder result = new StringBuilder();
        Node current = head;

        while (current != null) {
            result.append(current.data);

            if (current.next != null) {
                result.append(System.lineSeparator());
            }

            current = current.next;
        }

        return result.toString();
    }
}
