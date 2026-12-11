class EmergencyHeap {

    private Request[] heap = new Request[8];
    private int size;

    int size() {
        return size;
    }

    boolean isEmpty() {
        return size == 0;
    }

    private boolean higherPriority(Request a, Request b) {
        if (a.urgency != b.urgency) {
            return a.urgency > b.urgency;
        }

        return a.arrivalSequence < b.arrivalSequence;
    }

    private void expand() {
        Request[] larger = new Request[heap.length * 2];

        for (int i = 0; i < size; i++) {
            larger[i] = heap[i];
        }

        heap = larger;
    }

    private void swap(int a, int b) {
        Request temporary = heap[a];
        heap[a] = heap[b];
        heap[b] = temporary;
    }

    boolean contains(String id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].id.equals(id)) {
                return true;
            }
        }

        return false;
    }

    boolean insert(Request request) {
        if (request == null
                || request.type != RequestType.EMERGENCY
                || request.state != RequestState.PENDING
                || request.urgency < 1
                || request.urgency > 5
                || contains(request.id)) {
            return false;
        }

        if (size == heap.length) {
            expand();
        }

        heap[size] = request;
        size++;

        siftUp(size - 1);

        return true;
    }

    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;

            if (!higherPriority(heap[index], heap[parent])) {
                break;
            }

            swap(index, parent);
            index = parent;
        }
    }

    private void siftDown(int index) {
        while (true) {
            int left = index * 2 + 1;
            int right = index * 2 + 2;
            int best = index;

            if (left < size
                    && higherPriority(heap[left], heap[best])) {
                best = left;
            }

            if (right < size
                    && higherPriority(heap[right], heap[best])) {
                best = right;
            }

            if (best == index) {
                break;
            }

            swap(index, best);
            index = best;
        }
    }

    Request peek() {
        return size == 0 ? null : heap[0];
    }

    Request poll() {
        return size == 0 ? null : removeAt(0);
    }

    Request remove(String id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].id.equals(id)) {
                return removeAt(i);
            }
        }

        return null;
    }

    private Request removeAt(int index) {
        Request removed = heap[index];

        size--;
        heap[index] = heap[size];
        heap[size] = null;

        if (index < size) {
            int parent = (index - 1) / 2;

            if (index > 0
                    && higherPriority(heap[index], heap[parent])) {
                siftUp(index);
            } else {
                siftDown(index);
            }
        }

        return removed;
    }

    Request[] toPriorityArray() {
        EmergencyHeap copy = new EmergencyHeap();

        copy.heap = heap.clone();
        copy.size = size;

        Request[] result = new Request[size];

        for (int i = 0; i < result.length; i++) {
            result[i] = copy.poll();
        }

        return result;
    }
}
