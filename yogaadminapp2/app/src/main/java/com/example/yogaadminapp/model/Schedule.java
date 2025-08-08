package com.example.yogaadminapp.model;

public class Schedule {
    private String id;
    private String courseId;
    private String date;
    private String teacher;
    private String comments;
    public Schedule() {}
    public Schedule(String id, String courseId, String date, String teacher, String comments) {
        this.id = id;
        this.courseId = courseId;
        this.date = date;
        this.teacher = teacher;
        this.comments = comments;
    }
    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCourseId() { return courseId; }
    public String getDate() { return date; }
    public String getTeacher() { return teacher; }
    public String getComments() { return comments; }

}
