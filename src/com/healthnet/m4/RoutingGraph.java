package com.healthnet.m4;

import java.util.*;

public class RoutingGraph {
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
        public double weight; // baseline travel time in minutes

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

    public void addEdge(int from, int to, double weight) {
        Edge edge = new Edge(from, to, weight);
        adjList.get(from).add(edge);
        allEdges.add(edge);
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

    public void printGraph() {
        System.out.println("\033[36mRouting Graph:\033[0m");
        for (Node node : nodes.values()) {
            System.out.println("\033[33m[" + node.id + "] " + node.name + "\033[0m");
            List<Edge> edges = adjList.get(node.id);
            if (edges != null && !edges.isEmpty()) {
                for (Edge edge : edges) {
                    Node target = nodes.get(edge.to);
                    String targetName = target != null ? target.name : "Unknown";
                    System.out.println("  └───(" + edge.weight + " mins)───> " + targetName + " [" + edge.to + "]");
                }
            } else {
                System.out.println("  └── (no outgoing edges)");
            }
        }
    }
}
