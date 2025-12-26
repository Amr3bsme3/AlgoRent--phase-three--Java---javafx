package com.example.dashboard;

import java.util.*;

public class TaskManager {
    private Map<String, List<String>> taskGraph = new HashMap<>();
    private Set<String> visited = new HashSet<>();
    private Set<String> recursionStack = new HashSet<>();

    // Add task with its dependencies
    public void addTask(String task, List<String> dependencies) {
        if (dependencies.contains(task)) {
            System.err.println("❌ Error: Task \"" + task + "\" cannot depend on itself.");
            return;
        }
        taskGraph.put(task, dependencies);
    }

    // Internal helper for cycle detection
    private boolean detectCycleUtil(String task) {
        if (!visited.contains(task)) {
            visited.add(task);
            recursionStack.add(task);
            for (String neighbor : taskGraph.getOrDefault(task, new ArrayList<>())) {
                if (!visited.contains(neighbor) && detectCycleUtil(neighbor)) {
                    return true;
                } else if (recursionStack.contains(neighbor)) {
                    return true;
                }
            }
        }
        recursionStack.remove(task);
        return false;
    }

    // Public method to check cycles in the graph
    public boolean detectCycle() {
        visited.clear();
        recursionStack.clear();
        for (String task : taskGraph.keySet()) {
            if (detectCycleUtil(task)) return true;
        }
        return false;
    }

    // DFS to resolve dependencies
    private void dfs(String task) {
        if (visited.contains(task)) return;
        visited.add(task);
        for (String dep : taskGraph.getOrDefault(task, new ArrayList<>())) {
            dfs(dep);
        }
        System.out.println("✓ Task completed: " + task);
    }

    // Resolve dependencies for a single task
    public void resolveTask(String task) {
        if (!taskGraph.containsKey(task)) {
            System.err.println("⚠ Task \"" + task + "\" is not defined.");
            return;
        }

        if (taskGraph.get(task).isEmpty()) {
            System.out.println("\n--- Resolving dependencies for: " + task + " ---");
            System.out.println("🟢 No requirements. You can proceed with: " + task);
            return;
        }

        visited.clear();
        System.out.println("\n--- Resolving dependencies for: " + task + " ---");
        dfs(task);
    }

    // Resolve a list of tasks
    public void resolveMultiple(List<String> goals) {
        for (String goal : goals) {
            resolveTask(goal);
        }
    }

    public Map<String, List<String>> getTaskGraph() {
        return taskGraph;
    }
}