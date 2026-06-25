package com.healthnet.m2;

import java.util.ArrayList;
import java.util.List;

public class BPlusTree {
    private static final int M = 4; // Max children for internal node, max keys is M - 1

    public static abstract class Node {
        public boolean isLeaf;
        public int numKeys;
        public int[] keys = new int[M]; // Max keys is M - 1, extra slot for splitting
    }

    public static class InternalNode extends Node {
        public Node[] children = new Node[M + 1]; // Children pointers, extra slot for splitting

        public InternalNode() {
            this.isLeaf = false;
        }
    }

    public static class LeafNode extends Node {
        public String[] values = new String[M]; // Log records
        public LeafNode next; // Linked list of leaf nodes

        public LeafNode() {
            this.isLeaf = true;
        }
    }

    private Node root = new LeafNode();

    public String search(int key) {
        LeafNode leaf = findLeaf(root, key);
        for (int i = 0; i < leaf.numKeys; i++) {
            if (leaf.keys[i] == key) return leaf.values[i];
        }
        return null;
    }

    public List<String> searchRange(int low, int high) {
        List<String> result = new ArrayList<>();
        LeafNode leaf = findLeaf(root, low);
        while (leaf != null) {
            for (int i = 0; i < leaf.numKeys; i++) {
                if (leaf.keys[i] >= low && leaf.keys[i] <= high) {
                    result.add(String.format("{\"key\":%d,\"val\":\"%s\"}", leaf.keys[i], leaf.values[i].replace("\"", "\\\"")));
                }
            }
            if (leaf.numKeys > 0 && leaf.keys[leaf.numKeys - 1] > high) {
                break;
            }
            leaf = leaf.next;
        }
        return result;
    }

    private LeafNode findLeaf(Node node, int key) {
        if (node.isLeaf) {
            return (LeafNode) node;
        }
        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.numKeys && key >= internal.keys[i]) {
            i++;
        }
        return findLeaf(internal.children[i], key);
    }

    public void insert(int key, String val) {
        Node r = root;
        if (r.numKeys == M - 1) {
            InternalNode s = new InternalNode();
            root = s;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, key, val);
        } else {
            insertNonFull(r, key, val);
        }
    }

    private void insertNonFull(Node node, int key, String val) {
        if (node.isLeaf) {
            LeafNode leaf = (LeafNode) node;
            int i = leaf.numKeys - 1;
            while (i >= 0 && key < leaf.keys[i]) {
                leaf.keys[i + 1] = leaf.keys[i];
                leaf.values[i + 1] = leaf.values[i];
                i--;
            }
            leaf.keys[i + 1] = key;
            leaf.values[i + 1] = val;
            leaf.numKeys++;
        } else {
            InternalNode internal = (InternalNode) node;
            int i = internal.numKeys - 1;
            while (i >= 0 && key < internal.keys[i]) {
                i--;
            }
            i++;
            Node child = internal.children[i];
            if (child.numKeys == M - 1) {
                splitChild(internal, i, child);
                if (key >= internal.keys[i]) {
                    i++;
                }
            }
            insertNonFull(internal.children[i], key, val);
        }
    }

    private void splitChild(InternalNode parent, int i, Node child) {
        if (child.isLeaf) {
            LeafNode cLeaf = (LeafNode) child;
            LeafNode zLeaf = new LeafNode();
            int mid = (M - 1) / 2;
            int splitCount = cLeaf.numKeys - mid;

            zLeaf.numKeys = splitCount;
            for (int j = 0; j < splitCount; j++) {
                zLeaf.keys[j] = cLeaf.keys[mid + j];
                zLeaf.values[j] = cLeaf.values[mid + j];
                cLeaf.values[mid + j] = null;
            }
            cLeaf.numKeys = mid;

            zLeaf.next = cLeaf.next;
            cLeaf.next = zLeaf;

            for (int j = parent.numKeys; j >= i + 1; j--) {
                parent.children[j + 1] = parent.children[j];
            }
            parent.children[i + 1] = zLeaf;

            for (int j = parent.numKeys - 1; j >= i; j--) {
                parent.keys[j + 1] = parent.keys[j];
            }
            parent.keys[i] = zLeaf.keys[0];
            parent.numKeys++;
        } else {
            InternalNode cInternal = (InternalNode) child;
            InternalNode zInternal = new InternalNode();
            int mid = (M - 1) / 2;
            int splitCount = cInternal.numKeys - mid - 1;

            zInternal.numKeys = splitCount;
            for (int j = 0; j < splitCount; j++) {
                zInternal.keys[j] = cInternal.keys[mid + 1 + j];
            }
            for (int j = 0; j <= splitCount; j++) {
                zInternal.children[j] = cInternal.children[mid + 1 + j];
                cInternal.children[mid + 1 + j] = null;
            }
            int promoteKey = cInternal.keys[mid];
            cInternal.numKeys = mid;

            for (int j = parent.numKeys; j >= i + 1; j--) {
                parent.children[j + 1] = parent.children[j];
            }
            parent.children[i + 1] = zInternal;

            for (int j = parent.numKeys - 1; j >= i; j--) {
                parent.keys[j + 1] = parent.keys[j];
            }
            parent.keys[i] = promoteKey;
            parent.numKeys++;
        }
    }

    // ASCII representation of tree
    public void printTree() {
        printTreeRec(root, "", true);
        System.out.println("\nLinked Leaf Scan (Range Query Path):");
        LeafNode curr = findFirstLeaf(root);
        System.out.print("  ");
        while (curr != null) {
            System.out.print("[");
            for (int i = 0; i < curr.numKeys; i++) {
                System.out.print(curr.keys[i]);
                if (i < curr.numKeys - 1) System.out.print(",");
            }
            System.out.print("]");
            if (curr.next != null) {
                System.out.print(" ──> ");
            }
            curr = curr.next;
        }
        System.out.println();
    }

    private void printTreeRec(Node node, String prefix, boolean isTail) {
        if (node == null) return;
        
        System.out.print(prefix + (isTail ? "└── " : "├── ") + "[");
        for (int i = 0; i < node.numKeys; i++) {
            System.out.print(node.keys[i]);
            if (i < node.numKeys - 1) System.out.print(", ");
        }
        System.out.println("]" + (node.isLeaf ? " (Leaf)" : ""));
        
        if (!node.isLeaf) {
            InternalNode internal = (InternalNode) node;
            for (int i = 0; i <= internal.numKeys; i++) {
                if (internal.children[i] != null) {
                    printTreeRec(internal.children[i], prefix + (isTail ? "    " : "│   "), i == internal.numKeys);
                }
            }
        }
    }

    private LeafNode findFirstLeaf(Node node) {
        if (node.isLeaf) return (LeafNode) node;
        return findFirstLeaf(((InternalNode) node).children[0]);
    }
}
