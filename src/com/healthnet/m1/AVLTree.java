package com.healthnet.m1;

import com.healthnet.model.MedicalRecord;
import java.util.ArrayList;
import java.util.List;

public class AVLTree {
    public static class Node {
        public MedicalRecord record;
        public int height;
        public Node left, right;

        public Node(MedicalRecord record) {
            this.record = record;
            this.height = 1;
        }
    }

    private Node root;

    public void insert(MedicalRecord record) {
        root = insertRec(root, record);
    }

    private Node insertRec(Node node, MedicalRecord record) {
        if (node == null) return new Node(record);

        if (record.getRecordId() < node.record.getRecordId()) {
            node.left = insertRec(node.left, record);
        } else if (record.getRecordId() > node.record.getRecordId()) {
            node.right = insertRec(node.right, record);
        } else {
            return node; // Duplicate IDs not allowed
        }

        node.height = 1 + Math.max(height(node.left), height(node.right));

        int balance = getBalance(node);

        // Case 1: Left Left
        if (balance > 1 && record.getRecordId() < node.left.record.getRecordId()) {
            return rightRotate(node);
        }

        // Case 2: Right Right
        if (balance < -1 && record.getRecordId() > node.right.record.getRecordId()) {
            return leftRotate(node);
        }

        // Case 3: Left Right
        if (balance > 1 && record.getRecordId() > node.left.record.getRecordId()) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }

        // Case 4: Right Left
        if (balance < -1 && record.getRecordId() < node.right.record.getRecordId()) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }

        return node;
    }

    public void delete(int recordId) {
        root = deleteRec(root, recordId);
    }

    private Node deleteRec(Node root, int recordId) {
        if (root == null) return root;

        if (recordId < root.record.getRecordId()) {
            root.left = deleteRec(root.left, recordId);
        } else if (recordId > root.record.getRecordId()) {
            root.right = deleteRec(root.right, recordId);
        } else {
            // Node with only one child or no child
            if ((root.left == null) || (root.right == null)) {
                Node temp = root.left != null ? root.left : root.right;

                if (temp == null) {
                    temp = root;
                    root = null;
                } else {
                    root = temp; // Copy the contents of the non-empty child
                }
            } else {
                // Node with two children: Get the inorder successor
                Node temp = minValueNode(root.right);

                root.record = temp.record;

                // Delete the inorder successor
                root.right = deleteRec(root.right, temp.record.getRecordId());
            }
        }

        if (root == null) return root;

        root.height = Math.max(height(root.left), height(root.right)) + 1;

        int balance = getBalance(root);

        // Case 1: Left Left
        if (balance > 1 && getBalance(root.left) >= 0) {
            return rightRotate(root);
        }

        // Case 2: Left Right
        if (balance > 1 && getBalance(root.left) < 0) {
            root.left = leftRotate(root.left);
            return rightRotate(root);
        }

        // Case 3: Right Right
        if (balance < -1 && getBalance(root.right) <= 0) {
            return leftRotate(root);
        }

        // Case 4: Right Left
        if (balance < -1 && getBalance(root.right) > 0) {
            root.right = rightRotate(root.right);
            return leftRotate(root);
        }

        return root;
    }

    private Node minValueNode(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public MedicalRecord search(int recordId) {
        Node res = searchRec(root, recordId);
        return res != null ? res.record : null;
    }

    private Node searchRec(Node node, int recordId) {
        if (node == null || node.record.getRecordId() == recordId) {
            return node;
        }
        if (recordId < node.record.getRecordId()) {
            return searchRec(node.left, recordId);
        }
        return searchRec(node.right, recordId);
    }

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left = T2;

        // Update heights
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;

        // Return new root
        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;

        // Perform rotation
        y.left = x;
        x.right = T2;

        // Update heights
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;

        // Return new root
        return y;
    }

    public List<MedicalRecord> getInOrder() {
        List<MedicalRecord> list = new ArrayList<>();
        inOrder(root, list);
        return list;
    }

    private void inOrder(Node node, List<MedicalRecord> list) {
        if (node != null) {
            inOrder(node.left, list);
            list.add(node.record);
            inOrder(node.right, list);
        }
    }

    // ASCII representation of tree
    public void printTree() {
        if (root == null) {
            System.out.println(" (Tree is empty)");
            return;
        }
        printTreeRec(root, "", true, "");
    }

    private void printTreeRec(Node node, String prefix, boolean isTail, String dir) {
        if (node == null) return;
        String dirLabel = dir.isEmpty() ? "" : "(" + dir + ") ";
        int lh = node.left == null ? 0 : node.left.height;
        int rh = node.right == null ? 0 : node.right.height;
        int bf = lh - rh;
        System.out.println(prefix + (isTail ? "└── " : "├── ") + dirLabel + "Record #" + node.record.getRecordId() + " [" + node.record.getDiagnosis() + "] (Height:" + node.height + ", BF:" + bf + ")");
        
        List<Node> children = new ArrayList<>();
        List<String> dirs = new ArrayList<>();
        if (node.left != null) {
            children.add(node.left);
            dirs.add("L");
        }
        if (node.right != null) {
            children.add(node.right);
            dirs.add("R");
        }
        
        for (int i = 0; i < children.size(); i++) {
            printTreeRec(children.get(i), prefix + (isTail ? "    " : "│   "), i == children.size() - 1, dirs.get(i));
        }
    }
}
