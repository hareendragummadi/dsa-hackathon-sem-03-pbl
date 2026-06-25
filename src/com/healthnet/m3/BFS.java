package com.healthnet.m3;

import java.util.*;

public class BFS {
    public static List<Integer> findShortestPath(DepartmentGraph graph, int startId, int endId) {
        if (!graph.getNodes().containsKey(startId) || !graph.getNodes().containsKey(endId)) {
            return Collections.emptyList();
        }

        Queue<Integer> queue = new LinkedList<>();
        Map<Integer, Integer> parentMap = new HashMap<>();
        Set<Integer> visited = new HashSet<>();

        queue.add(startId);
        visited.add(startId);
        parentMap.put(startId, null);

        boolean found = false;
        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (current == endId) {
                found = true;
                break;
            }

            List<DepartmentGraph.Edge> neighbors = graph.getAdjList().get(current);
            if (neighbors != null) {
                for (DepartmentGraph.Edge edge : neighbors) {
                    if (!visited.contains(edge.to)) {
                        visited.add(edge.to);
                        parentMap.put(edge.to, current);
                        queue.add(edge.to);
                    }
                }
            }
        }

        if (!found) return Collections.emptyList();

        List<Integer> path = new ArrayList<>();
        Integer curr = endId;
        while (curr != null) {
            path.add(0, curr);
            curr = parentMap.get(curr);
        }
        return path;
    }
}
