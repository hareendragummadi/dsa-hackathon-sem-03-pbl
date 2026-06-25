package com.healthnet.m4;

import java.util.*;

public class FloydWarshall {
    public static class FloydWarshallResult {
        public int[] nodeIds;
        public String[] nodeNames;
        public double[][] distMatrix;

        public FloydWarshallResult(int[] nodeIds, String[] nodeNames, double[][] distMatrix) {
            this.nodeIds = nodeIds;
            this.nodeNames = nodeNames;
            this.distMatrix = distMatrix;
        }

        public void printResult() {
            System.out.println("\033[36mFloyd-Warshall All-Pairs Shortest Path Matrix:\033[0m");
            System.out.print(String.format("%-15s", ""));
            for (String name : nodeNames) {
                System.out.print(String.format("%-15s", name));
            }
            System.out.println();

            for (int i = 0; i < distMatrix.length; i++) {
                System.out.print(String.format("\033[33m%-15s\033[0m", nodeNames[i]));
                for (int j = 0; j < distMatrix[i].length; j++) {
                    if (distMatrix[i][j] == Double.MAX_VALUE) {
                        System.out.print(String.format("\033[31m%-15s\033[0m", "INF"));
                    } else {
                        System.out.print(String.format("%-15.2f", distMatrix[i][j]));
                    }
                }
                System.out.println();
            }
        }
    }

    public static FloydWarshallResult computeAllPairsShortestPath(RoutingGraph graph) {
        int n = graph.getNodes().size();
        int[] nodeIds = new int[n];
        String[] nodeNames = new String[n];
        Map<Integer, Integer> idToIndex = new HashMap<>();

        int idx = 0;
        for (RoutingGraph.Node node : graph.getNodes().values()) {
            nodeIds[idx] = node.id;
            nodeNames[idx] = node.name;
            idToIndex.put(node.id, idx);
            idx++;
        }

        double[][] dist = new double[n][n];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.MAX_VALUE);
            dist[i][i] = 0.0;
        }

        for (RoutingGraph.Edge edge : graph.getAllEdges()) {
            Integer fromIdx = idToIndex.get(edge.from);
            Integer toIdx = idToIndex.get(edge.to);
            if (fromIdx != null && toIdx != null) {
                dist[fromIdx][toIdx] = Math.min(dist[fromIdx][toIdx], edge.weight);
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] != Double.MAX_VALUE && dist[k][j] != Double.MAX_VALUE) {
                        if (dist[i][k] + dist[k][j] < dist[i][j]) {
                            dist[i][j] = dist[i][k] + dist[k][j];
                        }
                    }
                }
            }
        }

        return new FloydWarshallResult(nodeIds, nodeNames, dist);
    }
}
