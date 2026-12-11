public class GraphTests {

    private static int passed = 0;

    private static void check(
            boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    public static void main(String[] args) {

        CampusGraph graph = new CampusGraph();

        check(graph.size() == 0,
                "Empty graph");

        check(graph.route("A", "B") == null,
                "Route on empty graph");

        check(graph.addVertex("A"), "Insert A");
        check(graph.addVertex("B"), "Insert B");
        check(graph.addVertex("C"), "Insert C");
        check(graph.addVertex("D"), "Insert D");
        check(graph.addVertex("X"), "Insert isolated X");

        check(!graph.addVertex("A"),
                "Reject duplicate vertex");

        check(!graph.addRoad("A", "B", -1),
                "Reject negative weight");

        check(!graph.addRoad("A", "Z", 2),
                "Reject unknown vertex");

        check(graph.addRoad("A", "B", 2), "Road A-B");
        check(graph.addRoad("B", "C", 3), "Road B-C");
        check(graph.addRoad("A", "C", 8), "Road A-C");
        check(graph.addRoad("C", "D", 2), "Road C-D");
        check(graph.addRoad("B", "D", 7), "Road B-D");

        check(!graph.addRoad("B", "A", 2),
                "Reject duplicate road");

        graph.freeze();

        check(graph.isFrozen(),
                "Graph initialization finished");

        check(!graph.addVertex("E"),
                "Reject vertex after initialization");

        check(!graph.addRoad("A", "D", 1),
                "Reject road after initialization");

        CampusGraph.Route route =
                graph.route("A", "D");

        check(route != null,
                "Reference route exists");

        check(route.cost == 7,
                "Reference route cost is 7");

        check(route.path.equals("A -> B -> C -> D"),
                "Reference shortest path");

        check(graph.route("D", "A").cost == 7,
                "Two-way roads");

        check(graph.route("A", "X") == null,
                "Unreachable destination");

        check(graph.route("A", "Z") == null,
                "Unknown destination");

        check(graph.route("A", "A").cost == 0,
                "Same source and destination");

        // Bonus B-2: dynamic road closures

        check(graph.closeRoad("C", "D"),
                "Close C-D");

        route = graph.route("A", "D");

        check(route != null && route.cost == 9,
                "Shortest route changes after closure");

        check(route.path.equals("A -> B -> D"),
                "Alternative shortest path");

        check(!graph.closeRoad("C", "D"),
                "Reject repeated closure");

        check(graph.closeRoad("B", "D"),
                "Close B-D");

        check(graph.route("A", "D") == null,
                "Destination unreachable after closures");

        check(graph.reopenRoad("C", "D"),
                "Reopen C-D");

        check(graph.route("A", "D").cost == 7,
                "Original shortest route restored");

        check(graph.reopenRoad("B", "D"),
                "Reopen B-D");

        check(!graph.reopenRoad("B", "D"),
                "Reject reopening open road");

        check(!graph.closeRoad("A", "X"),
                "Reject nonexistent road closure");

        // Zero-cost roads and graph expansion

        CampusGraph expanded = new CampusGraph();

        for (int i = 0; i < 20; i++) {
            expanded.addVertex("N" + i);
        }

        check(expanded.size() == 20,
                "Graph storage expansion");

        check(expanded.addRoad("N0", "N19", 0),
                "Accept zero-cost road");

        expanded.freeze();

        check(expanded.route("N0", "N19").cost == 0,
                "Zero-cost shortest route");

        System.out.println();
        System.out.println(
                "ALL " + passed + " GRAPH TESTS PASSED");
    }
}
