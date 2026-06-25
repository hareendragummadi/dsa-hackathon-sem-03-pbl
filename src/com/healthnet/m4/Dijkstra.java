package com.healthnet.m4;

import java.util.*;

public class Dijkstra {
    public static class PathResult {
        public List<Integer> path = new ArrayList<>();
        public double cost;

        public PathResult(List<Integer> path, double cost) {
            this.path = path;
            this.cost = cost;
        }

        public void printResult(RoutingGraph graph) {
            System.out.println("\033[36mShortest Path:\033[0m");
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

    public static PathResult findShortestPath(RoutingGraph graph, int startId, int endId) {
        Map<Integer, Double> distances = new HashMap<>();
        Map<Integer, Integer> parents = new HashMap<>();
        PriorityQueue<NodeDistance> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.distance));

        for (int nodeId : graph.getNodes().keySet()) {
            distances.put(nodeId, Double.MAX_VALUE);
            parents.put(nodeId, null);
        }

        distances.put(startId, 0.0);
        pq.add(new NodeDistance(startId, 0.0));

        while (!pq.isEmpty()) {
            NodeDistance curr = pq.poll();
            int u = curr.nodeId;

            if (curr.distance > distances.get(u)) continue;
            if (u == endId) break;

            List<RoutingGraph.Edge> neighbors = graph.getAdjList().get(u);
            if (neighbors != null) {
                for (RoutingGraph.Edge edge : neighbors) {
                    int v = edge.to;
                    double newDist = distances.get(u) + edge.weight;
                    if (newDist < distances.get(v)) {
                        distances.put(v, newDist);
                        parents.put(v, u);
                        pq.add(new NodeDistance(v, newDist));
                    }
                }
            }
        }

        if (distances.get(endId) == Double.MAX_VALUE) {
            return new PathResult(Collections.emptyList(), Double.MAX_VALUE);
        }

        List<Integer> path = new ArrayList<>();
        Integer curr = endId;
        while (curr != null) {
            path.add(0, curr);
            curr = parents.get(curr);
        }

        return new PathResult(path, distances.get(endId));
    }

    private static class NodeDistance {
        int nodeId;
        double distance;

        NodeDistance(int nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }
    }
}
