package com.example.dashboard;

import java.util.*;

public class Graph {
    private Map<String, Map<String, Double>> adjList;

    public Graph() {
        adjList = new HashMap<>();
    }

    public void addVertex(String vertex) {
        adjList.putIfAbsent(vertex, new HashMap<>());
    }

    public void addEdge(String v1, String v2, double weight) {
        adjList.get(v1).put(v2, weight);
        adjList.get(v2).put(v1, weight); // Undirected graph
    }

    public List<String> dijkstra(String start, String end) {
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.comparing(distances::get));
        Set<String> visited = new HashSet<>();

        for (String vertex : adjList.keySet()) {
            distances.put(vertex, Double.POSITIVE_INFINITY);
            previous.put(vertex, null);
        }
        distances.put(start, 0.0);
        pq.offer(start);

        while (!pq.isEmpty()) {
            String current = pq.poll();
            if (visited.contains(current)) continue;
            visited.add(current);

            if (current.equals(end)) break;

            for (Map.Entry<String, Double> neighbor : adjList.get(current).entrySet()) {
                String next = neighbor.getKey();
                double weight = neighbor.getValue();
                double newDist = distances.get(current) + weight;

                if (newDist < distances.get(next)) {
                    distances.put(next, newDist);
                    previous.put(next, current);
                    pq.offer(next);
                }
            }
        }

        List<String> path = new ArrayList<>();
        for (String at = end; at != null; at = previous.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path.get(0).equals(start) ? path : Collections.emptyList();
    }
}