package com.healthnet.m2;

public class SegmentTree {
    public static class SegNode {
        public int start, end;
        public int sum;
        public int max;
        public SegNode left, right;

        public SegNode(int start, int end) {
            this.start = start;
            this.end = end;
        }

        public void printNode(String prefix, boolean isLeft) {
            System.out.println(prefix + (isLeft ? "├── " : "└── ") + "[" + start + "-" + end + "] sum=" + sum + ", max=" + max);
            if (left != null || right != null) {
                if (left != null) {
                    left.printNode(prefix + (isLeft ? "│   " : "    "), right != null);
                } else {
                    System.out.println(prefix + (isLeft ? "│   " : "    ") + "├── [null]");
                }
                if (right != null) {
                    right.printNode(prefix + (isLeft ? "│   " : "    "), false);
                } else {
                    System.out.println(prefix + (isLeft ? "│   " : "    ") + "└── [null]");
                }
            }
        }
    }

    private SegNode root;
    private int[] data;

    public SegmentTree(int[] array) {
        if (array == null || array.length == 0) return;
        this.data = array.clone();
        this.root = buildTree(array, 0, array.length - 1);
    }

    private SegNode buildTree(int[] array, int start, int end) {
        if (start > end) return null;
        SegNode node = new SegNode(start, end);
        if (start == end) {
            node.sum = array[start];
            node.max = array[start];
        } else {
            int mid = start + (end - start) / 2;
            node.left = buildTree(array, start, mid);
            node.right = buildTree(array, mid + 1, end);
            if (node.left != null && node.right != null) {
                node.sum = node.left.sum + node.right.sum;
                node.max = Math.max(node.left.max, node.right.max);
            }
        }
        return node;
    }

    public void update(int index, int value) {
        if (index < 0 || index >= data.length) return;
        data[index] = value;
        updateTree(root, index, value);
    }

    private void updateTree(SegNode node, int index, int value) {
        if (node == null) return;
        if (node.start == node.end && node.start == index) {
            node.sum = value;
            node.max = value;
            return;
        }
        int mid = node.start + (node.end - node.start) / 2;
        if (index <= mid) {
            updateTree(node.left, index, value);
        } else {
            updateTree(node.right, index, value);
        }
        if (node.left != null && node.right != null) {
            node.sum = node.left.sum + node.right.sum;
            node.max = Math.max(node.left.max, node.right.max);
        }
    }

    public int querySum(int start, int end) {
        return querySum(root, start, end);
    }

    private int querySum(SegNode node, int start, int end) {
        if (node == null || start > node.end || end < node.start) {
            return 0;
        }
        if (start <= node.start && end >= node.end) {
            return node.sum;
        }
        return querySum(node.left, start, end) + querySum(node.right, start, end);
    }

    public int queryMax(int start, int end) {
        return queryMax(root, start, end);
    }

    private int queryMax(SegNode node, int start, int end) {
        if (node == null || start > node.end || end < node.start) {
            return Integer.MIN_VALUE;
        }
        if (start <= node.start && end >= node.end) {
            return node.max;
        }
        return Math.max(queryMax(node.left, start, end), queryMax(node.right, start, end));
    }

    public int[] getData() {
        return data;
    }

    public void printTree() {
        if (root == null) {
            System.out.println("[Empty Segment Tree]");
            return;
        }
        System.out.println("Segment Tree:");
        root.printNode("", false);
    }
}
