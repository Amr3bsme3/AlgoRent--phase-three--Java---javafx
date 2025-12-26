package com.example.dashboard;

public class Job {
    private String title;
    private String company;
    private String url;

    public Job(String title, String company, String url) {
        this.title = title;
        this.company = company;
        this.url = url;
    }

    public String getTitle() { return title; }
    public String getCompany() { return company; }
    public String getUrl() { return url; }
}