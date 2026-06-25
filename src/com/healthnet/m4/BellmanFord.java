package com.healthnet.m4;

import java.util.*;

public class BellmanFord {
    public static class BellmanFordResult {
        public List<Integer> path = new ArrayList<>();
        public double cost;
        public boolean hasNegativeCycle;

        public BellmanFordResult(List<Integer> path, double cost, boolean hasNegativeCycle) {
            this.path = path;
            this.cost = cost;
            this.hasNegativeCycle = hasNegativeCycle;
        }

        public void printResult(RoutingGraph graph) {
            System.out.println("\033[36mBellman-Ford Shortest Path:\033[0m");
            if (hasNegativeCycle) {
                System.out.println("\033[31mNegative-weight cycle detected! Path cannot be reliably found.\033[0m");
                return;
            }
            if (path.isEmpty()) {
                System.out.println("\033[31mNo path found. Cost: Infinity\033[0m");
            } else {
                System.out.println("\033[32mTotal Cost:\033[0m " + cost + " mins");
                System.out.print("Path: ");
                for (int i = 0; i < path.size(); i++) {
                    int id = path.get(i);
                    System.out.print(graph.getNodes().get(id).name + " [" + id + "]");
                    if (i < path.size() - 1) {
                        System.out.print(" -> ");
                    }
                }
                System.out.println();
            }
        }
    }

    public static BellmanFordResult findShortestPath(RoutingGraph graph, int startId, int endId) {
        Map<Integer, Double> distances = new HashMap<>();
        Map<Integer, Integer> parents = new HashMap<>();

        for (int nodeId : graph.getNodes().keySet()) {
            distances.put(nodeId, Double.MAX_VALUE);
            parents.put(nodeId, null);
        }

        distances.put(startId, 0.0);
        int numVertices = graph.getNodes().size();
        List<RoutingGraph.Edge> allEdges = graph.getAllEdges();

        // Relax edges V - 1 times
        for (int i = 1; i < numVertices; i++) {
            for (RoutingGraph.Edge edge : allEdges) {
                if (distances.get(edge.from) != Double.MAX_VALUE) {
                    double newDist = distances.get(edge.from) + edge.weight;
                    if (newDist < distances.get(edge.to)) {
                        distances.put(edge.to, newDist);
                        parents.put(edge.to, edge.from);
                    }
                }
            }
        }

        // Check for negative-weight cycles
        boolean hasNegativeCycle = false;
        for (RoutingGraph.Edge edge : allEdges) {
            if (distances.get(edge.from) != Double.MAX_VALUE) {
                if (distances.get(edge.from) + edge.weight < distances.get(edge.to)) {
                    hasNegativeCycle = true;
                    break;
                }
            }
        }

        if (hasNegativeCycle) {
            return new BellmanFordResult(Collections.emptyList(), 0.0, true);
        }

        if (distances.get(endId) == Double.MAX_VALUE) {
            return new BellmanFordResult(Collections.emptyList(), Double.MAX_VALUE, false);
        }

        List<Integer> path = new ArrayList<>();
        Integer curr = endId;
        while (curr != null) {
            path.add(0, curr);
            curr = parents.get(curr);
        }

        return new BellmanFordResult(path, distances.get(endId), false);
    }
}
