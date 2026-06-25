package com.healthnet.m3;

import java.util.*;

public class DFS {
    // Detect cycle in directed referral or process graph
    public static boolean hasCycle(DepartmentGraph graph) {
        Set<Integer> visiting = new HashSet<>();
        Set<Integer> visited = new HashSet<>();

        for (int nodeId : graph.getNodes().keySet()) {
            if (!visited.contains(nodeId)) {
                if (dfsCheckCycle(graph, nodeId, visiting, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dfsCheckCycle(DepartmentGraph graph, int current, Set<Integer> visiting, Set<Integer> visited) {
        visiting.add(current);

        List<DepartmentGraph.Edge> neighbors = graph.getAdjList().get(current);
        if (neighbors != null) {
            for (DepartmentGraph.Edge edge : neighbors) {
                int neighbor = edge.to;
                if (visiting.contains(neighbor)) {
                    return true; // Cycle detected
                }
                if (!visited.contains(neighbor)) {
                    if (dfsCheckCycle(graph, neighbor, visiting, visited)) {
                        return true;
                    }
                }
            }
        }

        visiting.remove(current);
        visited.add(current);
        return false;
    }

    public static List<Integer> getDfsTraversal(DepartmentGraph graph, int startId) {
        List<Integer> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();
        dfsTraverse(graph, startId, visited, result);
        return result;
    }

    private static void dfsTraverse(DepartmentGraph graph, int current, Set<Integer> visited, List<Integer> result) {
        visited.add(current);
        result.add(current);

        List<DepartmentGraph.Edge> neighbors = graph.getAdjList().get(current);
        if (neighbors != null) {
            for (DepartmentGraph.Edge edge : neighbors) {
                if (!visited.contains(edge.to)) {
                    dfsTraverse(graph, edge.to, visited, result);
                }
            }
        }
    }
}
