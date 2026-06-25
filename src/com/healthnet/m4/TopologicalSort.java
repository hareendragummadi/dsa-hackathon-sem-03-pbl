package com.healthnet.m4;

import java.util.*;

public class TopologicalSort {
    public static class Task {
        public String name;
        public List<String> dependencies; // Tasks that must be completed before this task

        public Task(String name, List<String> dependencies) {
            this.name = name;
            this.dependencies = dependencies;
        }
    }

    public static class ScheduleResult {
        public List<String> orderedTasks = new ArrayList<>();
        public boolean hasCycle;

        public ScheduleResult(List<String> orderedTasks, boolean hasCycle) {
            this.orderedTasks = orderedTasks;
            this.hasCycle = hasCycle;
        }

        public void printResult() {
            System.out.println("\033[36mTopological Sort Result:\033[0m");
            if (hasCycle) {
                System.out.println("\033[31mCycle detected! The tasks cannot be completed linearly.\033[0m");
            } else {
                System.out.println("\033[32mValid Schedule:\033[0m");
                for (int i = 0; i < orderedTasks.size(); i++) {
                    System.out.println((i + 1) + ". " + orderedTasks.get(i));
                }
            }
        }
    }

    public static ScheduleResult schedule(List<Task> tasks) {
        Map<String, List<String>> adjList = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> allTaskNames = new HashSet<>();

        for (Task task : tasks) {
            allTaskNames.add(task.name);
            inDegree.putIfAbsent(task.name, 0);
            adjList.putIfAbsent(task.name, new ArrayList<>());
        }

        for (Task task : tasks) {
            for (String dep : task.dependencies) {
                // Dependency 'dep' must happen before 'task.name'
                // This means directed edge dep -> task.name
                allTaskNames.add(dep);
                inDegree.putIfAbsent(dep, 0);
                adjList.putIfAbsent(dep, new ArrayList<>());

                adjList.get(dep).add(task.name);
                inDegree.put(task.name, inDegree.get(task.name) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (String taskName : allTaskNames) {
            if (inDegree.get(taskName) == 0) {
                queue.add(taskName);
            }
        }

        List<String> orderedList = new ArrayList<>();
        while (!queue.isEmpty()) {
            String curr = queue.poll();
            orderedList.add(curr);

            List<String> neighbors = adjList.get(curr);
            if (neighbors != null) {
                for (String neighbor : neighbors) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                    if (inDegree.get(neighbor) == 0) {
                        queue.add(neighbor);
                    }
                }
            }
        }

        boolean hasCycle = orderedList.size() < allTaskNames.size();
        return new ScheduleResult(orderedList, hasCycle);
    }
}
