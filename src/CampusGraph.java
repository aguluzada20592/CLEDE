class CampusGraph {

    static class Route {
        final String path;
        final long cost;

        Route(String path, long cost) {
            this.path = path;
            this.cost = cost;
        }
    }

    private String[] vertices = new String[8];
    private int[][] weights = new int[8][8];
    private boolean[][] closed = new boolean[8][8];

    private int size;
    private boolean frozen;

    CampusGraph() {
        for (int i = 0; i < weights.length; i++) {
            for (int j = 0; j < weights.length; j++) {
                weights[i][j] = -1;
            }
        }
    }

    int size() {
        return size;
    }

    private int indexOf(String id) {
        for (int i = 0; i < size; i++) {
            if (vertices[i].equals(id)) {
                return i;
            }
        }

        return -1;
    }

    boolean containsVertex(String id) {
        return indexOf(id) != -1;
    }

    private void expand() {
        int capacity = vertices.length * 2;

        String[] newVertices = new String[capacity];
        int[][] newWeights = new int[capacity][capacity];
        boolean[][] newClosed =
                new boolean[capacity][capacity];

        for (int i = 0; i < capacity; i++) {
            for (int j = 0; j < capacity; j++) {
                newWeights[i][j] = -1;
            }
        }

        for (int i = 0; i < size; i++) {
            newVertices[i] = vertices[i];

            for (int j = 0; j < size; j++) {
                newWeights[i][j] = weights[i][j];
                newClosed[i][j] = closed[i][j];
            }
        }

        vertices = newVertices;
        weights = newWeights;
        closed = newClosed;
    }

    boolean addVertex(String id) {
        if (frozen || id == null || id.isBlank()
                || containsVertex(id)) {
            return false;
        }

        if (size == vertices.length) {
            expand();
        }

        vertices[size++] = id;
        return true;
    }

    boolean addRoad(String from, String to, int weight) {
        int a = indexOf(from);
        int b = indexOf(to);

        if (frozen || a < 0 || b < 0 || a == b
                || weight < 0 || weights[a][b] != -1) {
            return false;
        }

        weights[a][b] = weight;
        weights[b][a] = weight;

        return true;
    }

    void freeze() {
        frozen = true;
    }

    boolean isFrozen() {
        return frozen;
    }

    boolean closeRoad(String from, String to) {
        return setRoadClosed(from, to, true);
    }

    boolean reopenRoad(String from, String to) {
        return setRoadClosed(from, to, false);
    }

    private boolean setRoadClosed(
            String from, String to, boolean value) {

        int a = indexOf(from);
        int b = indexOf(to);

        if (a < 0 || b < 0 || weights[a][b] == -1
                || closed[a][b] == value) {
            return false;
        }

        closed[a][b] = value;
        closed[b][a] = value;

        return true;
    }

    Route route(String from, String to) {
        int source = indexOf(from);
        int target = indexOf(to);

        if (source < 0 || target < 0) {
            return null;
        }

        long[] distance = new long[size];
        boolean[] visited = new boolean[size];
        int[] previous = new int[size];

        for (int i = 0; i < size; i++) {
            distance[i] = Long.MAX_VALUE;
            previous[i] = -1;
        }

        distance[source] = 0;

        for (int step = 0; step < size; step++) {

            int current = -1;

            for (int i = 0; i < size; i++) {
                if (!visited[i]
                        && distance[i] != Long.MAX_VALUE) {

                    if (current == -1
                            || distance[i] < distance[current]
                            || (distance[i] == distance[current]
                            && vertices[i].compareTo(
                                    vertices[current]) < 0)) {
                        current = i;
                    }
                }
            }

            if (current == -1) {
                break;
            }

            visited[current] = true;

            if (current == target) {
                break;
            }

            for (int next = 0; next < size; next++) {

                if (!visited[next]
                        && weights[current][next] >= 0
                        && !closed[current][next]) {

                    long newDistance =
                            distance[current]
                            + weights[current][next];

                    if (newDistance < distance[next]) {
                        distance[next] = newDistance;
                        previous[next] = current;
                    }
                }
            }
        }

        if (distance[target] == Long.MAX_VALUE) {
            return null;
        }

        String path = vertices[target];
        int current = target;

        while (current != source) {
            current = previous[current];
            path = vertices[current] + " -> " + path;
        }

        return new Route(path, distance[target]);
    }
}
