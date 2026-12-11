import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.util.Locale;

public class Main {

    private static void checkArguments(
            String[] parts, int expected) {

        if (parts.length != expected) {
            throw new IllegalArgumentException(
                    "Incorrect number of arguments for "
                    + parts[0] + ". Use HELP for command syntax.");
        }
    }

    private static int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Invalid integer: " + value);
        }
    }

    private static String help() {
        return String.join(System.lineSeparator(),
                "CLEDE COMMANDS",
                "VERTEX <id>",
                "ROAD <from> <to> <weight>",
                "INIT",
                "VEHICLE <id> <location> <ROUTINE|EMERGENCY|BOTH>",
                "DELETE_VEHICLE <id>",
                "VEHICLE_INFO <id>",
                "VEHICLES",
                "PACKAGE <id> <destination>",
                "FIND_PACKAGE <id>",
                "DELETE_PACKAGE <id>",
                "ROUTINE <requestId> <packageId>",
                "EMERGENCY <requestId> <destination> <urgency>",
                "DISPATCH",
                "COMPLETE <requestId>",
                "CANCEL <requestId>",
                "REQUEST <id>",
                "REQUESTS",
                "PENDING",
                "ROUTE <from> <to>",
                "CLOSE <from> <to>",
                "REOPEN <from> <to>",
                "TREE",
                "AUDIT",
                "HELP",
                "EXIT");
    }

    static String execute(Dispatcher dispatcher, String line) {
        String input = line.trim();

        if (input.isEmpty()) {
            return "";
        }

        String[] parts = input.split("\\s+");
        String command = parts[0].toUpperCase(Locale.ROOT);

        try {
            String result;

            switch (command) {
                case "VERTEX":
                    checkArguments(parts, 2);
                    result = dispatcher.addVertex(parts[1]);
                    break;

                case "ROAD":
                    checkArguments(parts, 4);
                    result = dispatcher.addRoad(
                            parts[1], parts[2],
                            parseInteger(parts[3]));
                    break;

                case "INIT":
                    checkArguments(parts, 1);
                    result = dispatcher.initialize();
                    break;

                case "VEHICLE":
                    checkArguments(parts, 4);
                    result = dispatcher.addVehicle(
                            parts[1], parts[2],
                            parts[3].toUpperCase(Locale.ROOT));
                    break;

                case "DELETE_VEHICLE":
                    checkArguments(parts, 2);
                    result = dispatcher.deleteVehicle(parts[1]);
                    break;

                case "VEHICLE_INFO":
                    checkArguments(parts, 2);
                    result = dispatcher.showVehicle(parts[1]);
                    break;

                case "VEHICLES":
                    checkArguments(parts, 1);
                    result = dispatcher.showVehicles();
                    break;

                case "PACKAGE":
                    checkArguments(parts, 3);
                    result = dispatcher.addPackage(
                            parts[1], parts[2]);
                    break;

                case "FIND_PACKAGE":
                    checkArguments(parts, 2);
                    result = dispatcher.showPackage(parts[1]);
                    break;

                case "DELETE_PACKAGE":
                    checkArguments(parts, 2);
                    result = dispatcher.deletePackage(parts[1]);
                    break;

                case "ROUTINE":
                    checkArguments(parts, 3);
                    result = dispatcher.addRoutine(
                            parts[1], parts[2]);
                    break;

                case "EMERGENCY":
                    checkArguments(parts, 4);
                    result = dispatcher.addEmergency(
                            parts[1], parts[2],
                            parseInteger(parts[3]));
                    break;

                case "DISPATCH":
                    checkArguments(parts, 1);
                    result = dispatcher.dispatch();
                    break;

                case "COMPLETE":
                    checkArguments(parts, 2);
                    result = dispatcher.complete(parts[1]);
                    break;

                case "CANCEL":
                    checkArguments(parts, 2);
                    result = dispatcher.cancel(parts[1]);
                    break;

                case "REQUEST":
                    checkArguments(parts, 2);
                    result = dispatcher.showRequest(parts[1]);
                    break;

                case "REQUESTS":
                    checkArguments(parts, 1);
                    result = dispatcher.showRequests();
                    break;

                case "PENDING":
                    checkArguments(parts, 1);
                    result = dispatcher.showPending();
                    break;

                case "ROUTE":
                    checkArguments(parts, 3);
                    result = dispatcher.showRoute(
                            parts[1], parts[2]);
                    break;

                case "CLOSE":
                    checkArguments(parts, 3);
                    result = dispatcher.closeRoad(
                            parts[1], parts[2]);
                    break;

                case "REOPEN":
                    checkArguments(parts, 3);
                    result = dispatcher.reopenRoad(
                            parts[1], parts[2]);
                    break;

                case "TREE":
                    checkArguments(parts, 1);
                    result = dispatcher.showTree();
                    break;

                case "AUDIT":
                    checkArguments(parts, 1);
                    dispatcher.audit.append("OK AUDIT");
                    return dispatcher.audit.display();

                case "HELP":
                    checkArguments(parts, 1);
                    result = help();
                    break;

                case "EXIT":
                    checkArguments(parts, 1);
                    result = "Simulation ended.";
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Unknown command: " + parts[0]);
            }

            String description = "OK " + input;

            if (command.equals("DISPATCH")
                    || command.equals("COMPLETE")
                    || command.equals("CANCEL")) {
                description += " | " + result;
            }

            dispatcher.audit.append(description);

            return result;

        } catch (IllegalArgumentException exception) {
            String error = "ERROR: " + exception.getMessage();

            dispatcher.audit.append(
                    input + " | " + error);

            return error;
        }
    }

    public static void main(String[] args) throws IOException {
        Dispatcher dispatcher = new Dispatcher();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in));

        System.out.println(
                "Campus Logistics and Emergency Dispatch Engine");

        System.out.println(
                "Type HELP to view available commands.");

        String line;

        while ((line = reader.readLine()) != null) {
            String result = execute(dispatcher, line);

            if (!result.isEmpty()) {
                System.out.println(result);
            }

            if (line.trim().equalsIgnoreCase("EXIT")) {
                break;
            }
        }
    }
}
