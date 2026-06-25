package com.healthnet.m2;

public class FenwickTree {
    private int[] tree;
    private int[] original;
    private int size;

    public FenwickTree(int[] array) {
        if (array == null) {
            array = new int[0];
        }
        this.size = array.length;
        this.original = array.clone();
        this.tree = new int[size + 1];
        for (int i = 0; i < size; i++) {
            initUpdate(i + 1, array[i]);
        }
    }

    private void initUpdate(int index, int delta) {
        while (index <= size) {
            tree[index] += delta;
            index += index & (-index);
        }
    }

    public void update(int index, int newValue) {
        if (index < 0 || index >= size) return;
        int delta = newValue - original[index];
        original[index] = newValue;
        int treeIndex = index + 1;
        while (treeIndex <= size) {
            tree[treeIndex] += delta;
            treeIndex += treeIndex & (-treeIndex);
        }
    }

    public int query(int index) {
        // Query cumulative sum up to 0-based index
        int sum = 0;
        int treeIndex = index + 1;
        while (treeIndex > 0) {
            sum += tree[treeIndex];
            treeIndex -= treeIndex & (-treeIndex);
        }
        return sum;
    }

    public int queryRange(int left, int right) {
        if (left < 0 || right >= size || left > right) return 0;
        return query(right) - query(left - 1);
    }

    public int[] getOriginal() {
        return original;
    }

    public int[] getTree() {
        return tree;
    }

    public void printTree() {
        System.out.println("\033[36mFenwick Tree (Binary Indexed Tree):\033[0m");
        System.out.print("Original Array: [");
        for (int i = 0; i < size; i++) {
            System.out.print("\033[33m" + original[i] + "\033[0m" + (i < size - 1 ? ", " : ""));
        }
        System.out.println("]");

        System.out.print("BIT Array:      [");
        for (int i = 1; i <= size; i++) {
            System.out.print("\033[32m" + tree[i] + "\033[0m" + (i < size ? ", " : ""));
        }
        System.out.println("]");
    }
}
