# Campus Logistics and Emergency Dispatch Engine (CLEDE)

CSCI 2304 - Data Structures and Algorithms
Fall 2026

## Team Members

| Name | Student ID | Role |
|---|---|---|
| Aghaverdi Guluzada | 20592 | Data structures and testing |
| Ysuif Bashirov | 20269 | Routing and dispatch integration |

## Language and Environment

- Java 25 LTS
- Developed using GitHub Codespaces
- No external libraries or dependencies
- Console-based application

## Project Overview

CLEDE is a deterministic simulation of campus logistics and
emergency vehicle dispatch. It manages packages, vehicles,
routine requests, emergency requests, campus routes and
chronological audit events.

## Data Structures

- Custom binary search tree with AVL balancing
- Custom singly linked vehicle list
- Custom linked FIFO routine queue
- Custom binary emergency max-heap
- Custom adjacency matrix
- Dijkstra shortest-path algorithm
- Custom doubly linked audit log
- Array-based request registry

## Build Instructions

Run the following commands from the project root:

```bash
mkdir -p out
javac -d out src/*.java
```

## Run Instructions

Interactive mode:

```bash
java -cp out Main
```

Reference scenario:

```bash
java -cp out Main < samples/reference.txt
```

## Command Syntax

| Command | Description |
|---|---|
| VERTEX id | Add a campus vertex |
| ROAD from to weight | Add a two-way road |
| INIT | Finalize the campus map |
| VEHICLE id location capability | Add a vehicle |
| DELETE_VEHICLE id | Delete an available vehicle |
| VEHICLE_INFO id | Inspect a vehicle |
| VEHICLES | Display all vehicles |
| PACKAGE id destination | Insert a package |
| FIND_PACKAGE id | Find a package |
| DELETE_PACKAGE id | Delete a package |
| ROUTINE requestId packageId | Add a routine request |
| EMERGENCY requestId destination urgency | Add an emergency |
| DISPATCH | Assign one serviceable request |
| COMPLETE requestId | Complete an assigned request |
| CANCEL requestId | Cancel a pending request |
| REQUEST id | Inspect a request |
| REQUESTS | Display all requests |
| PENDING | Display pending requests |
| ROUTE from to | Calculate the shortest route |
| CLOSE from to | Close a road |
| REOPEN from to | Reopen a road |
| TREE | Display AVL tree statistics |
| AUDIT | Display the chronological audit log |
| HELP | Display command syntax |
| EXIT | End the simulation |

Vehicle capabilities: ROUTINE, EMERGENCY or BOTH.

Emergency urgency: integers from 1 to 5.

## Simulation Rules

- Emergency requests have priority over routine requests.
- Emergencies are ordered by decreasing urgency and
  increasing arrival sequence.
- Routine requests follow FIFO order.
- Unserviceable requests remain pending in their original order.
- Vehicles are selected using the shortest reachable route.
- Equal route costs are resolved by lexicographical vehicle ID.
- Busy vehicles cannot be reassigned or deleted.
- Completion moves the vehicle to the request destination.
- Only pending requests may be cancelled.
- Packages referenced by active requests cannot be deleted.
- Roads cannot be added after INIT.
- Assigned trips are not interrupted by new emergencies
  or road closures.

## Input Validation

- IDs are case-sensitive.
- IDs may contain letters, digits, underscores and hyphens.
- Duplicate IDs within the same entity type are rejected.
- Request IDs cannot be reused.
- Deleted package and vehicle IDs may be reused.
- Roads are undirected and have nonnegative integer weights.
- Duplicate roads and self-loops are rejected.
- Invalid commands, arguments and state transitions produce
  error messages without terminating the simulation.
- Unreachable routes are reported.
- Command names and vehicle capabilities are case-insensitive.
- Blank input lines are ignored.
- Audit events use increasing event numbers.

## Claimed Bonuses

### B-1: AVL Package Index (+10)

The package tree maintains AVL balance after insertion
and deletion and supports LL, RR, LR and RL rotations.

Demonstration:

```bash
java -cp out Main < samples/avl.txt
```

The TREE command displays the root, height, balance status
and rotation counters.

### B-2: Dynamic Road Closures (+10)

Roads can be closed and reopened. Dijkstra recalculates
routes using currently open roads.

Demonstration:

```bash
java -cp out Main < samples/closures.txt
```

Expected route costs: 7, 9, unreachable, and 7.

## Automated Tests

Compile the application and tests:

```bash
mkdir -p out
javac -d out src/*.java tests/*.java
```

Execute all test suites:

```bash
java -cp out StructureTests
java -cp out GraphTests
java -cp out DispatcherTests
bash tests/scenarios.sh
```

Test results obtained during development:

| Test Suite | Passed Checks |
|---|---:|
| StructureTests | 343 |
| GraphTests | 40 |
| DispatcherTests | 70 |
| Scenario tests | 14 |
| Total | 467 |

Tests cover empty structures, duplicate IDs, BST deletion,
AVL rotations, FIFO ordering, heap priority, unreachable
routes, vehicle selection, cancellation, illegal state
transitions, audit chronology and deterministic output.

## Reference Scenario

Emergency E1 is assigned to vehicle V1 before routine R1.

Shortest route: A -> B -> C -> D

Total travel cost: 7

After completing E1, V1 is available at D and R1 remains pending.

## Team Contributions

### Aghaverdi Guluzada

- Managed the data-structures development branch.
- Integrated the data models, package tree, vehicle list,
  routine queue, emergency heap and audit log.
- Ran data structure tests and AVL demonstrations.
- Ran automated scenario tests.
- Merged components and verified the combined application.

### Yusif Bashirov

- Managed the routing-dispatcher development branch.
- Integrated the campus graph, Dijkstra routing,
  road closures, request registry and dispatcher.
- Integrated the command interface.
- Ran graph and dispatcher integration tests.
- Prepared reference and road closure sample inputs.

Both members participated in repository collaboration,
integration and testing.