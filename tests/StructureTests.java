public class StructureTests {

    private static int passed;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    private static CampusPackage pkg(String id) {
        return new CampusPackage(id, "A");
    }

    private static Request routine(String id, long sequence) {
        return new Request(
                id, "A", sequence,
                RequestType.ROUTINE, "P1", 0);
    }

    private static Request emergency(
            String id, long sequence, int urgency) {

        return new Request(
                id, "A", sequence,
                RequestType.EMERGENCY, null, urgency);
    }

    private static PackageTree tree(String... ids) {
        PackageTree tree = new PackageTree();

        for (String id : ids) {
            tree.insert(pkg(id));
        }

        return tree;
    }

    private static void testPackageTree() {
        PackageTree tree = new PackageTree();

        check(tree.isEmpty(), "Empty package tree");
        check(tree.find("P1") == null, "Empty tree search");
        check(!tree.delete("P1"), "Empty tree deletion");
        check(tree.insert(pkg("P2")), "Package insertion");
        check(!tree.insert(pkg("P2")), "Reject duplicate package");
        check(tree.find("P2") != null, "Find existing package");
        check(tree.find("P9") == null, "Missing package");
        check(tree.delete("P2"), "Delete single root");
        check(tree.isEmpty(), "Tree empty after deletion");

        tree = tree("B", "A", "C");

        check(tree.delete("A"), "Leaf deletion");
        check(tree.find("A") == null, "Leaf removed");
        check(tree.size() == 2, "Size after leaf deletion");

        tree = tree("B", "A");

        check(tree.delete("B"), "One-child deletion");
        check("A".equals(tree.rootId()), "Child becomes root");

        tree = tree("D", "B", "F", "A", "C", "E", "G");

        check(tree.delete("D"), "Two-child deletion");
        check(tree.find("D") == null, "Deleted root absent");
        check(tree.find("E") != null, "Successor preserved");
        check(tree.size() == 6, "Size after two-child deletion");
        check(tree.isBalanced(), "Balanced after deletion");
    }

    private static void testAVL() {
        PackageTree ll = tree("C", "B", "A");

        check("B".equals(ll.rootId()), "AVL LL root");
        check(ll.getRightRotations() == 1, "AVL right rotation");
        check(ll.isBalanced(), "AVL LL balance");

        PackageTree rr = tree("A", "B", "C");

        check("B".equals(rr.rootId()), "AVL RR root");
        check(rr.getLeftRotations() == 1, "AVL left rotation");
        check(rr.isBalanced(), "AVL RR balance");

        PackageTree lr = tree("C", "A", "B");

        check("B".equals(lr.rootId()), "AVL LR root");
        check(lr.getLeftRotations() == 1
                && lr.getRightRotations() == 1,
                "AVL left-right rotation");
        check(lr.isBalanced(), "AVL LR balance");

        PackageTree rl = tree("A", "C", "B");

        check("B".equals(rl.rootId()), "AVL RL root");
        check(rl.getLeftRotations() == 1
                && rl.getRightRotations() == 1,
                "AVL right-left rotation");
        check(rl.isBalanced(), "AVL RL balance");

        PackageTree deletion = tree("D", "B", "E", "A", "C");

        int rotations = deletion.getRightRotations();

        check(deletion.delete("E"), "AVL deletion");
        check(deletion.getRightRotations() > rotations,
                "AVL rebalances after deletion");
        check(deletion.isBalanced(), "AVL deletion balance");

        PackageTree large = new PackageTree();

        for (int i = 0; i < 100; i++) {
            large.insert(pkg(String.format("P%03d", i)));
        }

        check(large.size() == 100, "AVL large insertion");
        check(large.isBalanced(), "AVL large tree balance");

        for (int i = 0; i < 100; i++) {
            check(large.delete(String.format("P%03d", i)),
                    "AVL delete package " + i);

            check(large.isBalanced(),
                    "AVL balance after deletion " + i);
        }

        check(large.isEmpty(), "AVL empty after all deletions");
    }

    private static void testVehicles() {
        VehicleList list = new VehicleList();

        check(list.isEmpty(), "Empty vehicle list");
        check(list.find("V1") == null, "Empty vehicle search");
        check(!list.delete("V1"), "Empty vehicle deletion");

        Vehicle v1 = new Vehicle("V1", "A", true, true);
        Vehicle v2 = new Vehicle("V2", "B", true, false);
        Vehicle v3 = new Vehicle("V3", "C", false, true);

        check(list.insert(v1), "Insert V1");
        check(list.insert(v2), "Insert V2");
        check(list.insert(v3), "Insert V3");
        check(!list.insert(v1), "Reject duplicate vehicle");
        check(list.size() == 3, "Vehicle list size");
        check(list.find("V2") == v2, "Find vehicle");
        check(!v2.canHandle(RequestType.EMERGENCY),
                "Routine-only capability");
        check(!v3.canHandle(RequestType.ROUTINE),
                "Emergency-only capability");

        check(list.assign("V1", "R1"), "Assign vehicle");
        check(v1.state == VehicleState.BUSY, "Busy vehicle");
        check(!list.assign("V1", "R2"), "Reject busy assignment");
        check(!list.delete("V1"), "Reject busy vehicle deletion");

        check(list.release("V1", "D"), "Release vehicle");
        check(v1.state == VehicleState.AVAILABLE,
                "Vehicle available");
        check(v1.location.equals("D"), "Vehicle location updated");
        check(v1.assignedRequestId == null, "Assignment cleared");
        check(!list.release("V1", "A"), "Reject invalid release");

        check(list.delete("V2"), "Delete middle vehicle");
        check(list.delete("V3"), "Delete tail vehicle");
        check(list.delete("V1"), "Delete head vehicle");
        check(list.isEmpty(), "Vehicle list empty again");
        check(list.insert(v1), "Insert after emptying list");
        check(list.toArray()[0] == v1, "Vehicle array conversion");
    }

    private static void testRoutineQueue() {
        RoutineQueue queue = new RoutineQueue();

        check(queue.isEmpty(), "Empty routine queue");
        check(queue.peek() == null, "Empty queue peek");
        check(queue.dequeue() == null, "Empty queue dequeue");
        check(queue.remove("R1") == null, "Empty queue removal");

        Request r1 = routine("R1", 1);
        Request r2 = routine("R2", 2);
        Request r3 = routine("R3", 3);
        Request r4 = routine("R4", 4);

        check(queue.enqueue(r1), "Enqueue R1");
        check(queue.enqueue(r2), "Enqueue R2");
        check(queue.enqueue(r3), "Enqueue R3");
        check(!queue.enqueue(r1), "Reject duplicate routine");
        check(!queue.enqueue(emergency("E1", 5, 3)),
                "Reject emergency in routine queue");

        check(queue.peek() == r1, "FIFO front");
        check(queue.size() == 3, "Peek preserves queue size");
        check(queue.remove("R2") == r2, "Remove middle routine");
        check(queue.enqueue(r4), "Enqueue after removal");

        check(queue.dequeue() == r1, "FIFO first");
        check(queue.dequeue() == r3, "FIFO second");
        check(queue.dequeue() == r4, "FIFO third");
        check(queue.isEmpty(), "Routine queue empty again");

        check(queue.enqueue(r1), "Enqueue into emptied queue");
        check(queue.remove("R1") == r1, "Remove only routine");
        check(queue.isEmpty(), "Queue empty after cancellation");
    }

    private static void testEmergencyHeap() {
        EmergencyHeap heap = new EmergencyHeap();

        check(heap.isEmpty(), "Empty emergency heap");
        check(heap.peek() == null, "Empty heap peek");
        check(heap.poll() == null, "Empty heap poll");
        check(heap.remove("E1") == null, "Empty heap removal");

        Request e1 = emergency("E1", 1, 2);
        Request e2 = emergency("E2", 2, 5);
        Request e3 = emergency("E3", 3, 5);
        Request e4 = emergency("E4", 4, 1);

        check(heap.insert(e1), "Insert E1");
        check(heap.insert(e3), "Insert E3");
        check(heap.insert(e2), "Insert E2");
        check(heap.insert(e4), "Insert E4");

        check(!heap.insert(e1), "Reject duplicate emergency");
        check(!heap.insert(routine("R1", 6)),
                "Reject routine in emergency heap");
        check(!heap.insert(emergency("E5", 5, 6)),
                "Reject invalid urgency");

        check(heap.peek() == e2, "Highest urgency and earliest arrival");

        Request[] ordered = heap.toPriorityArray();

        check(ordered[0] == e2 && ordered[1] == e3
                && ordered[2] == e1 && ordered[3] == e4,
                "Emergency priority order");

        check(heap.size() == 4, "Priority inspection preserves heap");
        check(heap.remove("E1") == e1, "Remove arbitrary emergency");
        check(heap.poll() == e2, "Equal urgency first arrival");
        check(heap.poll() == e3, "Equal urgency second arrival");
        check(heap.poll() == e4, "Lowest urgency last");
        check(heap.isEmpty(), "Heap empty again");

        for (int i = 0; i < 30; i++) {
            heap.insert(emergency("X" + i, i, 3));
        }

        check(heap.size() == 30, "Heap storage expansion");

        for (int i = 0; i < 30; i++) {
            check(heap.poll().id.equals("X" + i),
                    "Stable equal-priority order " + i);
        }
    }

    private static void testAuditLog() {
        AuditLog log = new AuditLog();

        check(log.isEmpty(), "Empty audit log");
        check(log.toArray().length == 0, "Empty audit array");

        log.append("Package inserted");
        log.append("Request assigned");
        log.append("Request completed");

        check(log.size() == 3, "Audit entry count");

        AuditLog.Entry[] entries = log.toArray();

        check(entries[0].eventNumber == 1, "First audit event");
        check(entries[1].eventNumber == 2, "Second audit event");
        check(entries[2].eventNumber == 3, "Third audit event");

        check(entries[0].description.equals("Package inserted"),
                "Original audit entry preserved");

        AuditLog.Entry[] reverse = log.toReverseArray();

        check(reverse[0].eventNumber == 3, "Reverse audit traversal");
        check(reverse[2].eventNumber == 1, "Reverse audit first event");
        check(log.display().contains("Request completed"),
                "Audit display");
    }

    public static void main(String[] args) {
        testPackageTree();
        testAVL();
        testVehicles();
        testRoutineQueue();
        testEmergencyHeap();
        testAuditLog();

        System.out.println();
        System.out.println("ALL " + passed
                + " STRUCTURE TESTS PASSED");
    }
}
