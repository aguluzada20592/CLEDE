set -eu

cd "$(dirname "$0")/.."

mkdir -p out
javac -d out src/*.java

temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT

java -cp out Main < samples/reference.txt > "$temp/reference"
java -cp out Main < samples/reference.txt > "$temp/reference2"
java -cp out Main < samples/avl.txt > "$temp/avl"
java -cp out Main < samples/closures.txt > "$temp/closures"

check() {
    if grep -Fq -- "$2" "$1"; then
        printf 'PASS: %s\n' "$3"
    else
        printf 'FAIL: %s\n' "$3"
        exit 1
    fi
}

check "$temp/reference" "ASSIGNED E1 -> V1 | route=A -> B -> C -> D | cost=7" "Emergency dispatch"
check "$temp/reference" "COMPLETED E1 | vehicle=V1 | location=D" "Emergency completion"
check "$temp/reference" "Request R1 | type=ROUTINE | state=PENDING" "Routine remains pending"
check "$temp/reference" "Vehicle V1 | location=D | state=AVAILABLE" "Vehicle location and availability"

cmp "$temp/reference" "$temp/reference2"
echo "PASS: Deterministic output"

check "$temp/avl" "balanced=true | leftRotations=0 | rightRotations=1" "AVL LL rotation"
check "$temp/avl" "balanced=true | leftRotations=1 | rightRotations=1" "AVL RR rotation"
check "$temp/avl" "balanced=true | leftRotations=2 | rightRotations=2" "AVL LR rotation"
check "$temp/avl" "balanced=true | leftRotations=3 | rightRotations=3" "AVL RL rotation"
check "$temp/avl" "size=4 | root=B | height=3 | balanced=true | leftRotations=3 | rightRotations=4" "AVL deletion rebalancing"

check "$temp/closures" "ROUTE A -> B -> C -> D | cost=7" "Original route"
check "$temp/closures" "ROUTE A -> B -> D | cost=9" "Alternative route"
check "$temp/closures" "Unreachable: A -> D" "Unreachable after closures"

if [ "$(grep -Fxc 'ROUTE A -> B -> C -> D | cost=7' "$temp/closures")" -ne 2 ]; then
    echo "FAIL: Route restoration"
    exit 1
fi

echo "PASS: Route restoration"

if grep -q '^ERROR:' "$temp/reference" "$temp/avl" "$temp/closures"; then
    echo "FAIL: Unexpected command error"
    exit 1
fi

echo "ALL SCENARIO TESTS PASSED"
