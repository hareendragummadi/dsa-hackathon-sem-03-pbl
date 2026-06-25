package com.healthnet.m3;

import java.util.*;

public class MST {
    public static class DisjointSet {
        private Map<Integer, Integer> parent = new HashMap<>();

        public void makeSet(int i) {
            parent.put(i, i);
        }

        public int find(int i) {
            if (parent.get(i) == i) {
                return i;
            }
            int root = find(parent.get(i));
            parent.put(i, root); // Path compression
            return root;
        }

        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                parent.put(rootI, rootJ);
            }
        }
    }

    public static List<DepartmentGraph.Edge> computeMST(DepartmentGraph graph) {
        List<DepartmentGraph.Edge> result = new ArrayList<>();
        List<DepartmentGraph.Edge> edges = new ArrayList<>();

        // Create undirected edges list (avoiding duplicate directed pairs if they represent the same connection)
        Set<String> uniqueKeys = new HashSet<>();
        for (DepartmentGraph.Edge edge : graph.getAllEdges()) {
            int u = Math.min(edge.from, edge.to);
            int v = Math.max(edge.from, edge.to);
            String key = u + "-" + v;
            if (!uniqueKeys.contains(key)) {
                uniqueKeys.add(key);
                edges.add(new DepartmentGraph.Edge(u, v, edge.weight));
            }
        }

        // Sort edges by weight
        edges.sort(Comparator.comparingDouble(e -> e.weight));

        DisjointSet ds = new DisjointSet();
        for (int nodeId : graph.getNodes().keySet()) {
            ds.makeSet(nodeId);
        }

        for (DepartmentGraph.Edge edge : edges) {
            int rootFrom = ds.find(edge.from);
            int rootTo = ds.find(edge.to);

            if (rootFrom != rootTo) {
                result.add(edge);
                ds.union(rootFrom, rootTo);
            }
        }

        return result;
    }
}
