package com.example.dashboard;

import java.util.*;

public class HealthFacilityFinder {
    private Map<String, List<String>> graph;
    private Map<String, List<String>> facilities;

    public HealthFacilityFinder() {
        // Initialize the graph
        graph = new HashMap<>();
        graph.put("Aswan", Arrays.asList("Kom Ombo", "Edfu", "Daraw", "Nile West", "Shalal"));
        graph.put("Kom Ombo", Arrays.asList("Aswan", "Edfu"));
        graph.put("Edfu", Arrays.asList("Aswan", "Kom Ombo", "Kafr El-Dawar"));
        graph.put("Daraw", Arrays.asList("Aswan", "Nasr", "Abu Simbel"));
        graph.put("Nasr", Arrays.asList("Daraw", "Abu Simbel"));
        graph.put("Abu Simbel", Arrays.asList("Nasr"));
        graph.put("Nile West", Arrays.asList("Aswan", "Al-Rawdah"));
        graph.put("Shalal", Arrays.asList("Aswan"));
        graph.put("Al-Rawdah", Arrays.asList("Nile West", "Aswan"));

        // Initialize health facilities
        facilities = new HashMap<>();
        facilities.put("Aswan", Arrays.asList(
                "Aswan Specialized Hospital", "Al-Masalla Specialized Hospital",
                "Ophthalmology Hospital (Aswan)", "Aswan University Hospital",
                "Aswan Teaching Hospital", "Aswan Eye & Laser Center",
                "Magdi Yacoub Heart Center", "Al-Kashif Specialized Hospital"
        ));
        facilities.put("Kom Ombo", Arrays.asList("Kom Ombo Central Hospital"));
        facilities.put("Edfu", Arrays.asList("Horus (Nile) Specialized Hospital", "Edfu General Hospital"));
        facilities.put("Daraw", Arrays.asList("Daraw Central Hospital"));
        facilities.put("Nasr", Arrays.asList("Nasr Al Nuba Central Hospital"));
        facilities.put("Abu Simbel", Arrays.asList("Abu Simbel International Hospital"));
        facilities.put("Nile West", Arrays.asList("West Aswan Hospital"));
        facilities.put("Shalal", Arrays.asList("Shalal Health Center"));
        facilities.put("Al-Rawdah", Arrays.asList("Al-Rawdah Hospital"));
    }

    public Map<Integer, List<String>> findFacilities(String start) {
        Queue<Pair> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();
        queue.add(new Pair(start, 0));
        visited.add(start);

        Map<Integer, List<String>> levelFacilities = new TreeMap<>();

        while (!queue.isEmpty()) {
            Pair current = queue.poll();
            String area = current.area;
            int level = current.level;

            if (facilities.containsKey(area) && !facilities.get(area).isEmpty()) {
                levelFacilities.putIfAbsent(level, new ArrayList<>());
                levelFacilities.get(level).addAll(facilities.get(area));
            }

            if (graph.containsKey(area)) {
                for (String neighbor : graph.get(area)) {
                    if (!visited.contains(neighbor)) {
                        visited.add(neighbor);
                        queue.add(new Pair(neighbor, level + 1));
                    }
                }
            }
        }

        return levelFacilities;
    }

    public Map<String, List<String>> getGraph() {
        return graph;
    }

    // Helper class to hold area name and BFS level
    static class Pair {
        String area;
        int level;

        Pair(String area, int level) {
            this.area = area;
            this.level = level;
        }
    }
}