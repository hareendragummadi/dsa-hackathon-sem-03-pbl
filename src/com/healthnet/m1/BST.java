package com.healthnet.m1;

import com.healthnet.model.Patient;
import java.util.ArrayList;
import java.util.List;

public class BST {
    public static class Node {
        public Patient patient;
        public Node left, right;

        public Node(Patient patient) {
            this.patient = patient;
        }
    }

    private Node root;

    public void insert(Patient patient) {
        root = insertRec(root, patient);
    }

    private Node insertRec(Node root, Patient patient) {
        if (root == null) {
            return new Node(patient);
        }
        if (patient.getPatientId() < root.patient.getPatientId()) {
            root.left = insertRec(root.left, patient);
        } else if (patient.getPatientId() > root.patient.getPatientId()) {
            root.right = insertRec(root.right, patient);
        }
        return root;
    }

    public void delete(int patientId) {
        root = deleteRec(root, patientId);
    }

    private Node deleteRec(Node root, int patientId) {
        if (root == null) return null;

        if (patientId < root.patient.getPatientId()) {
            root.left = deleteRec(root.left, patientId);
        } else if (patientId > root.patient.getPatientId()) {
            root.right = deleteRec(root.right, patientId);
        } else {
            // Node with only one child or no child
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;

            // Node with two children: Get the inorder successor (smallest in the right subtree)
            root.patient = minValue(root.right);

            // Delete the inorder successor
            root.right = deleteRec(root.right, root.patient.getPatientId());
        }
        return root;
    }

    private Patient minValue(Node root) {
        Patient minv = root.patient;
        while (root.left != null) {
            minv = root.left.patient;
            root = root.left;
        }
        return minv;
    }

    public Patient search(int patientId) {
        Node res = searchRec(root, patientId);
        return res != null ? res.patient : null;
    }

    private Node searchRec(Node root, int patientId) {
        if (root == null || root.patient.getPatientId() == patientId) {
            return root;
        }
        if (patientId < root.patient.getPatientId()) {
            return searchRec(root.left, patientId);
        }
        return searchRec(root.right, patientId);
    }

    public List<Patient> getInOrder() {
        List<Patient> list = new ArrayList<>();
        inOrderRec(root, list);
        return list;
    }

    private void inOrderRec(Node root, List<Patient> list) {
        if (root != null) {
            inOrderRec(root.left, list);
            list.add(root.patient);
            inOrderRec(root.right, list);
        }
    }

    public List<Patient> getPreOrder() {
        List<Patient> list = new ArrayList<>();
        preOrderRec(root, list);
        return list;
    }

    private void preOrderRec(Node root, List<Patient> list) {
        if (root != null) {
            list.add(root.patient);
            preOrderRec(root.left, list);
            preOrderRec(root.right, list);
        }
    }

    public List<Patient> getPostOrder() {
        List<Patient> list = new ArrayList<>();
        postOrderRec(root, list);
        return list;
    }

    private void postOrderRec(Node root, List<Patient> list) {
        if (root != null) {
            postOrderRec(root.left, list);
            postOrderRec(root.right, list);
            list.add(root.patient);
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
        System.out.println(prefix + (isTail ? "└── " : "├── ") + dirLabel + node.patient.getPatientId() + " [" + node.patient.getName() + "]");
        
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
