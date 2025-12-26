package com.example.dashboard;

import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class JobSearchHelper {
    public static List<Job> searchJobs(String specialization, String location) {
        List<Job> jobs = new ArrayList<>();

        try {
            // Create a more effective search query
            String query = specialization + " " + location;
            
            // Search on Wuzzuf
            String wuzzufQuery = "site:wuzzuf.net " + query;
            String wuzzufUrl = "https://www.google.com/search?q=" + URLEncoder.encode(wuzzufQuery, "UTF-8");
            jobs.add(new Job(specialization + " - وظائف على Wuzzuf", "وظائف شاغرة", wuzzufUrl));
            
            // Search on Bayt
            String baytQuery = "site:bayt.com " + query;
            String baytUrl = "https://www.google.com/search?q=" + URLEncoder.encode(baytQuery, "UTF-8");
            jobs.add(new Job(specialization + " - وظائف على Bayt", "وظائف شاغرة", baytUrl));
            
            // Search on LinkedIn
            String linkedinQuery = "site:linkedin.com/jobs " + query;
            String linkedinUrl = "https://www.google.com/search?q=" + URLEncoder.encode(linkedinQuery, "UTF-8");
            jobs.add(new Job(specialization + " - وظائف على LinkedIn", "وظائف شاغرة", linkedinUrl));
            
            // Direct search on Google
            String googleQuery = query + " وظائف";
            String googleUrl = "https://www.google.com/search?q=" + URLEncoder.encode(googleQuery, "UTF-8");
            jobs.add(new Job(specialization + " - بحث عام", "وظائف شاغرة", googleUrl));

        } catch (Exception e) {
            e.printStackTrace();
        }

        return jobs;
    }

    public static void openUrl(String url) {
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}