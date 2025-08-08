// Task.java
package com.example.app3;

public class Task {
    private String name;
    private String description;
    private String deadline;
    private int duration;
    private boolean isDone;

    public Task(String name, String description, String deadline, int duration) {
        this.name = name;
        this.description = description;
        this.deadline = deadline;
        this.duration = duration;
        this.isDone = false;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getDeadline() { return deadline; }
    public int getDuration() { return duration; }
    public boolean isDone() { return isDone; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setDeadline(String deadline) { this.deadline = deadline; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setDone(boolean done) { isDone = done; }
}
