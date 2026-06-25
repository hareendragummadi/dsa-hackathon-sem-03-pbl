package com.healthnet.m2;

import java.util.ArrayList;
import java.util.List;

public class BTree {
    private static final int T = 3; // Minimum degree (defines the range for number of keys)
    
    public static class BTreeNode {
        public int n; // Current number of keys
        public int[] keys = new int[2 * T - 1]; // Array of keys
        public String[] values = new String[2 * T - 1]; // Log values
        public BTreeNode[] children = new BTreeNode[2 * T]; // Child pointers
        public boolean leaf = true; // Is true when node is leaf

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{\"keys\":[");
            for (int i = 0; i < n; i++) {
                if (i > 0) sb.append(",");
                sb.append(String.format("{\"key\":%d,\"val\":\"%s\"}", keys[i], values[i].replace("\"", "\\\"")));
            }
            sb.append("],\"leaf\":").append(leaf);
            sb.append(",\"children\":[");
            if (!leaf) {
                for (int i = 0; i <= n; i++) {
                    if (i > 0) sb.append(",");
                    if (children[i] != null) {
                        sb.append(children[i].toJson());
                    } else {
                        sb.append("null");
                    }
                }
            }
            sb.append("]}");
            return sb.toString();
        }
    }

    private BTreeNode root = new BTreeNode();

    public String search(int key) {
        return search(root, key);
    }

    private String search(BTreeNode node, int key) {
        int i = 0;
        while (i < node.n && key > node.keys[i]) {
            i++;
        }
        if (i < node.n && key == node.keys[i]) {
            return node.values[i];
        }
        if (node.leaf) {
            return null;
        }
        return search(node.children[i], key);
    }

    public void insert(int key, String val) {
        BTreeNode r = root;
        if (r.n == 2 * T - 1) {
            BTreeNode s = new BTreeNode();
            root = s;
            s.leaf = false;
            s.n = 0;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, key, val);
        } else {
            insertNonFull(r, key, val);
        }
    }

    private void insertNonFull(BTreeNode node, int key, String val) {
        int i = node.n - 1;
        if (node.leaf) {
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                node.values[i + 1] = node.values[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.values[i + 1] = val;
            node.n++;
        } else {
            while (i >= 0 && key < node.keys[i]) {
                i--;
            }
            i++;
            BTreeNode child = node.children[i];
            if (child.n == 2 * T - 1) {
                splitChild(node, i, child);
                if (key > node.keys[i]) {
                    i++;
                }
            }
            insertNonFull(node.children[i], key, val);
        }
    }

    private void splitChild(BTreeNode parent, int i, BTreeNode child) {
        BTreeNode z = new BTreeNode();
        z.leaf = child.leaf;
        z.n = T - 1;

        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = child.keys[j + T];
            z.values[j] = child.values[j + T];
        }

        if (!child.leaf) {
            for (int j = 0; j < T; j++) {
                z.children[j] = child.children[j + T];
            }
        }

        child.n = T - 1;

        for (int j = parent.n; j >= i + 1; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[i + 1] = z;

        for (int j = parent.n - 1; j >= i; j--) {
            parent.keys[j + 1] = parent.keys[j];
            parent.values[j + 1] = parent.values[j];
        }

        parent.keys[i] = child.keys[T - 1];
        parent.values[i] = child.values[T - 1];
        parent.n++;
    }

    // ASCII representation of tree
    public void printTree() {
        printTreeRec(root, "", true);
    }

    private void printTreeRec(BTreeNode node, String prefix, boolean isTail) {
        if (node == null) return;
        
        System.out.print(prefix + (isTail ? "└── " : "├── ") + "[");
        for (int i = 0; i < node.n; i++) {
            System.out.print(node.keys[i]);
            if (i < node.n - 1) System.out.print(", ");
        }
        System.out.println("]" + (node.leaf ? " (Leaf)" : ""));
        
        if (!node.leaf) {
            for (int i = 0; i <= node.n; i++) {
                if (node.children[i] != null) {
                    printTreeRec(node.children[i], prefix + (isTail ? "    " : "│   "), i == node.n);
                }
            }
        }
    }
}
