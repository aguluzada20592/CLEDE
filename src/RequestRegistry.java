class RequestRegistry {

    private Request[] requests = new Request[8];
    private int size;

    int size() {
        return size;
    }

    Request find(String id) {
        for (int i = 0; i < size; i++) {
            if (requests[i].id.equals(id)) {
                return requests[i];
            }
        }

        return null;
    }

    boolean insert(Request request) {
        if (request == null || find(request.id) != null) {
            return false;
        }

        if (size == requests.length) {
            expand();
        }

        requests[size++] = request;

        return true;
    }

    private void expand() {
        Request[] larger = new Request[requests.length * 2];

        for (int i = 0; i < size; i++) {
            larger[i] = requests[i];
        }

        requests = larger;
    }

    boolean hasActivePackageReference(String packageId) {
        for (int i = 0; i < size; i++) {
            Request request = requests[i];

            if (request.type == RequestType.ROUTINE
                    && packageId.equals(request.packageId)
                    && (request.state == RequestState.PENDING
                    || request.state == RequestState.ASSIGNED)) {

                return true;
            }
        }

        return false;
    }

    Request[] toArray() {
        Request[] result = new Request[size];

        for (int i = 0; i < size; i++) {
            result[i] = requests[i];
        }

        return result;
    }
}
