package com.healthnet.m3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DepartmentGraph {
    public static class Node {
        public int id;
        public String name;

        public Node(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public static class Edge {
        public int from;
        public int to;
        public double weight; // distance, transfer difficulty, etc.

        public Edge(int from, int to, double weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }
    }

    private Map<Integer, Node> nodes = new HashMap<>();
    private Map<Integer, List<Edge>> adjList = new HashMap<>();
    private List<Edge> allEdges = new ArrayList<>();

    public void addNode(int id, String name) {
        nodes.put(id, new Node(id, name));
        adjList.putIfAbsent(id, new ArrayList<>());
    }

    public void addEdge(int from, int to, double weight, boolean bidirectional) {
        Edge edge = new Edge(from, to, weight);
        adjList.get(from).add(edge);
        allEdges.add(edge);

        if (bidirectional) {
            Edge revEdge = new Edge(to, from, weight);
            adjList.get(to).add(revEdge);
        }
    }

    public Map<Integer, Node> getNodes() {
        return nodes;
    }

    public Map<Integer, List<Edge>> getAdjList() {
        return adjList;
    }

    public List<Edge> getAllEdges() {
        return allEdges;
    }

    public String getNodeName(int id) {
        Node node = nodes.get(id);
        return node != null ? node.name : "Unknown";
    }

    public void printGraph() {
        System.out.println("\033[36mDepartment Graph:\033[0m");
        for (Node node : nodes.values()) {
            System.out.println("\033[33m[" + node.id + "] " + node.name + "\033[0m");
            List<Edge> edges = adjList.get(node.id);
            if (edges != null && !edges.isEmpty()) {
                for (Edge edge : edges) {
                    System.out.println("  └───(" + edge.weight + ")───> " + getNodeName(edge.to) + " [" + edge.to + "]");
                }
            } else {
                System.out.println("  └── (no outgoing edges)");
            }
        }
    }
}
