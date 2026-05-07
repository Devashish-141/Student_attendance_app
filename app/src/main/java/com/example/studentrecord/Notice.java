package com.example.studentrecord;

public class Notice {
    private int id;
    private String category;
    private String title;
    private String description;
    private String date;

    public Notice() {}

    public Notice(int id, String category, String title, String description, String date) {
        this.id = id;
        this.category = category;
        this.title = title;
        this.description = description;
        this.date = date;
    }

    public Notice(String category, String title, String description, String date) {
        this.category = category;
        this.title = title;
        this.description = description;
        this.date = date;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
