public class DispatcherTests {

    private static int passed;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    private static String run(Dispatcher d, String command) {
        return Main.execute(d, command);
    }

    private static void expect(Dispatcher d, String command,
                               String expected, String name) {

        String result = run(d, command);

        check(result.contains(expected),
                name + " | " + result);
    }

    private static void error(Dispatcher d, String command) {
        check(run(d, command).startsWith("ERROR:"),
                "Reject " + command);
    }

    private static Dispatcher setup() {
        Dispatcher d = new Dispatcher();

        run(d, "VERTEX A");
        run(d, "VERTEX B");
        run(d, "VERTEX C");
        run(d, "VERTEX X");
        run(d, "ROAD A B 2");
        run(d, "ROAD B C 3");
        run(d, "INIT");

        return d;
    }

    private static void testPriority() {
        Dispatcher d = setup();

        run(d, "VEHICLE V1 A BOTH");
        run(d, "PACKAGE P1 B");
        run(d, "ROUTINE R1 P1");
        run(d, "ROUTINE R2 P1");
        run(d, "EMERGENCY E1 B 2");
        run(d, "EMERGENCY E2 C 5");
        run(d, "EMERGENCY E3 B 5");

        expect(d, "DISPATCH", "ASSIGNED E2 -> V1",
                "Highest urgency and earliest arrival");

        expect(d, "DISPATCH", "No assignment possible",
                "Busy vehicle cannot be reassigned");

        expect(d, "COMPLETE E2", "location=C",
                "Completion updates vehicle location");

        expect(d, "DISPATCH", "ASSIGNED E3 -> V1",
                "Equal urgency arrival order");

        run(d, "COMPLETE E3");

        expect(d, "DISPATCH", "ASSIGNED E1 -> V1",
                "Remaining emergency before routine");

        run(d, "COMPLETE E1");

        expect(d, "DISPATCH", "ASSIGNED R1 -> V1",
                "First routine request");

        run(d, "COMPLETE R1");

        expect(d, "DISPATCH", "ASSIGNED R2 -> V1",
                "Second routine request");

        run(d, "COMPLETE R2");

        expect(d, "DISPATCH", "No assignment possible",
                "Empty pending structures");
    }

    private static void testVehicleSelection() {
        Dispatcher d = setup();

        run(d, "VEHICLE V3 A BOTH");
        run(d, "VEHICLE V2 C BOTH");
        run(d, "VEHICLE V1 C BOTH");
        run(d, "VEHICLE V0 B ROUTINE");
        run(d, "EMERGENCY E1 C 5");

        expect(d, "DISPATCH", "ASSIGNED E1 -> V1",
                "Shortest route and vehicle ID tie");

        expect(d, "VEHICLE_INFO V0", "state=AVAILABLE",
                "Ineligible routine-only vehicle skipped");

        run(d, "COMPLETE E1");
        run(d, "EMERGENCY E2 A 5");

        expect(d, "DISPATCH", "ASSIGNED E2 -> V3",
                "Shortest route overrides vehicle ID");
    }

    private static void testSkipping() {
        Dispatcher d = setup();

        run(d, "VEHICLE V1 A BOTH");
        run(d, "EMERGENCY E1 X 5");
        run(d, "EMERGENCY E2 B 2");
        run(d, "PACKAGE P1 X");
        run(d, "PACKAGE P2 C");
        run(d, "ROUTINE R1 P1");
        run(d, "ROUTINE R2 P2");
        run(d, "ROUTINE R3 P2");

        expect(d, "DISPATCH", "ASSIGNED E2 -> V1",
                "Skip unreachable higher priority emergency");

        expect(d, "REQUEST E1", "state=PENDING",
                "Skipped emergency remains pending");

        run(d, "COMPLETE E2");

        expect(d, "DISPATCH", "ASSIGNED R2 -> V1",
                "Skip unreachable emergency and routine");

        expect(d, "REQUEST R1", "state=PENDING",
                "Skipped routine remains pending");

        run(d, "COMPLETE R2");

        expect(d, "DISPATCH", "ASSIGNED R3 -> V1",
                "Remaining routine order preserved");

        run(d, "COMPLETE R3");

        expect(d, "DISPATCH", "No assignment possible",
                "Only unreachable requests remain");

        run(d, "VEHICLE V2 X BOTH");

        expect(d, "DISPATCH", "ASSIGNED E1 -> V2",
                "Previously skipped emergency becomes serviceable");

        run(d, "COMPLETE E1");

        expect(d, "DISPATCH", "ASSIGNED R1 -> V2",
                "Previously skipped routine becomes serviceable");
    }

    private static void testCapabilities() {
        Dispatcher d = setup();

        run(d, "VEHICLE V1 A ROUTINE");
        run(d, "VEHICLE V2 C EMERGENCY");
        run(d, "PACKAGE P1 C");
        run(d, "ROUTINE R1 P1");
        run(d, "EMERGENCY E1 A 5");

        expect(d, "DISPATCH", "ASSIGNED E1 -> V2",
                "Emergency capability respected");

        expect(d, "DISPATCH", "ASSIGNED R1 -> V1",
                "Routine capability respected");

        expect(d, "REQUEST E1", "state=ASSIGNED",
                "Existing assignment is not interrupted");
    }

    private static void testValidation() {
        Dispatcher d = setup();

        run(d, "VEHICLE V1 A BOTH");
        run(d, "PACKAGE P1 B");
        run(d, "ROUTINE R1 P1");

        error(d, "VERTEX D");
        error(d, "VEHICLE V1 A BOTH");
        error(d, "VEHICLE V2 Z BOTH");
        error(d, "VEHICLE V2 A INVALID");
        error(d, "PACKAGE P1 B");
        error(d, "PACKAGE P2 Z");
        error(d, "PACKAGE bad! B");
        error(d, "ROUTINE R2 MISSING");
        error(d, "EMERGENCY R1 B 3");
        error(d, "EMERGENCY E1 B 0");
        error(d, "EMERGENCY E1 B 6");
        error(d, "EMERGENCY E1 B abc");
        error(d, "EMERGENCY E1");
        error(d, "UNKNOWN");
        error(d, "COMPLETE R1");
        error(d, "DELETE_PACKAGE P1");
        error(d, "CANCEL MISSING");

        run(d, "DISPATCH");

        error(d, "CANCEL R1");
        error(d, "DELETE_PACKAGE P1");
        error(d, "DELETE_VEHICLE V1");

        run(d, "COMPLETE R1");

        error(d, "COMPLETE R1");
        error(d, "CANCEL R1");
        error(d, "ROUTINE R1 P1");

        expect(d, "DELETE_PACKAGE P1", "Package deleted",
                "Delete package after completion");

        expect(d, "DELETE_VEHICLE V1", "Vehicle deleted",
                "Delete available vehicle");
    }

    private static void testCancellation() {
        Dispatcher d = setup();

        run(d, "VEHICLE V1 A BOTH");
        run(d, "PACKAGE P1 B");
        run(d, "PACKAGE P2 C");
        run(d, "ROUTINE R1 P1");
        run(d, "ROUTINE R2 P2");
        run(d, "ROUTINE R3 P2");
        run(d, "EMERGENCY E1 B 5");
        run(d, "EMERGENCY E2 B 3");

        expect(d, "CANCEL E1", "CANCELLED E1",
                "Cancel pending emergency");

        expect(d, "CANCEL R1", "CANCELLED R1",
                "Cancel pending routine");

        error(d, "CANCEL E1");
        error(d, "COMPLETE R1");

        expect(d, "DELETE_PACKAGE P1", "Package deleted",
                "Delete package after cancellation");

        expect(d, "DISPATCH", "ASSIGNED E2 -> V1",
                "Cancelled emergency removed from heap");

        run(d, "COMPLETE E2");

        expect(d, "DISPATCH", "ASSIGNED R2 -> V1",
                "Cancelled routine removed from queue");

        run(d, "COMPLETE R2");

        expect(d, "DISPATCH", "ASSIGNED R3 -> V1",
                "FIFO preserved after cancellation");
    }

    private static void testAudit() {
        Dispatcher d = new Dispatcher();

        run(d, "VERTEX A");
        run(d, "VERTEX A");
        run(d, "INIT");
        run(d, "VEHICLE V1 A BOTH");
        run(d, "EMERGENCY E1 A 5");
        run(d, "DISPATCH");
        run(d, "COMPLETE E1");
        run(d, "EMERGENCY E2 A 2");
        run(d, "CANCEL E2");

        AuditLog.Entry[] entries = d.audit.toArray();

        check(entries.length == 9, "Audit records every command");

        for (int i = 0; i < entries.length; i++) {
            check(entries[i].eventNumber == i + 1,
                    "Audit chronology event " + (i + 1));
        }

        check(entries[1].description.contains("ERROR:"),
                "Audit records errors");

        check(entries[5].description.contains("ASSIGNED E1"),
                "Audit records dispatch");

        check(entries[6].description.contains("COMPLETED E1"),
                "Audit records completion");

        check(entries[8].description.contains("CANCELLED E2"),
                "Audit records cancellation");

        expect(d, "AUDIT", "1 | OK VERTEX A",
                "Audit preserves previous entries");
    }

    public static void main(String[] args) {
        testPriority();
        testVehicleSelection();
        testSkipping();
        testCapabilities();
        testValidation();
        testCancellation();
        testAudit();

        System.out.println();
        System.out.println("ALL " + passed
                + " DISPATCHER TESTS PASSED");
    }
}
