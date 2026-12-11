class PackageTree {

    private static class Node {
        CampusPackage data;
        Node left;
        Node right;
        int height = 1;

        Node(CampusPackage data) {
            this.data = data;
        }
    }

    private Node root;
    private int size;
    private int leftRotations;
    private int rightRotations;

    int size() {
        return size;
    }

    boolean isEmpty() {
        return root == null;
    }

    CampusPackage find(String id) {
        Node current = root;

        while (current != null) {
            int comparison = id.compareTo(current.data.id);

            if (comparison == 0) {
                return current.data;
            }

            if (comparison < 0) {
                current = current.left;
            } else {
                current = current.right;
            }
        }

        return null;
    }

    boolean insert(CampusPackage item) {
        if (item == null || find(item.id) != null) {
            return false;
        }

        root = insertNode(root, item);
        size++;
        return true;
    }

    private Node insertNode(Node node, CampusPackage item) {
        if (node == null) {
            return new Node(item);
        }

        if (item.id.compareTo(node.data.id) < 0) {
            node.left = insertNode(node.left, item);
        } else {
            node.right = insertNode(node.right, item);
        }

        return balance(node);
    }

    boolean delete(String id) {
        if (find(id) == null) {
            return false;
        }

        root = deleteNode(root, id);
        size--;
        return true;
    }

    private Node deleteNode(Node node, String id) {
        if (node == null) {
            return null;
        }

        int comparison = id.compareTo(node.data.id);

        if (comparison < 0) {
            node.left = deleteNode(node.left, id);
        } else if (comparison > 0) {
            node.right = deleteNode(node.right, id);
        } else {
            if (node.left == null) {
                return node.right;
            }

            if (node.right == null) {
                return node.left;
            }

            Node successor = node.right;

            while (successor.left != null) {
                successor = successor.left;
            }

            node.data = successor.data;
            node.right = deleteNode(node.right, successor.data.id);
        }

        return balance(node);
    }

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    int height() {
        return height(root);
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(
                height(node.left),
                height(node.right)
        );
    }

    private int balanceFactor(Node node) {
        return height(node.left) - height(node.right);
    }

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        Node temporary = newRoot.right;

        newRoot.right = node;
        node.left = temporary;

        updateHeight(node);
        updateHeight(newRoot);

        rightRotations++;
        return newRoot;
    }

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        Node temporary = newRoot.left;

        newRoot.left = node;
        node.right = temporary;

        updateHeight(node);
        updateHeight(newRoot);

        leftRotations++;
        return newRoot;
    }

    private Node balance(Node node) {
        updateHeight(node);

        int factor = balanceFactor(node);

        if (factor > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }

            return rotateRight(node);
        }

        if (factor < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }

            return rotateLeft(node);
        }

        return node;
    }

    String rootId() {
        return root == null ? null : root.data.id;
    }

    int getLeftRotations() {
        return leftRotations;
    }

    int getRightRotations() {
        return rightRotations;
    }

    boolean isBalanced() {
        return checkBalance(root);
    }

    private boolean checkBalance(Node node) {
        if (node == null) {
            return true;
        }

        return Math.abs(balanceFactor(node)) <= 1
                && checkBalance(node.left)
                && checkBalance(node.right);
    }
}
