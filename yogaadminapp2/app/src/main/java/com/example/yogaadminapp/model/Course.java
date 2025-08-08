package com.example.yogaadminapp.model;

import java.io.Serializable;

public class Course implements Serializable {

    public String id;
    public String dayOfWeek;
    public String timeOfCourse;
    public int capacity;
    public int duration;
    public double price;
    public String type;
    public String description;

    // Bắt buộc phải có constructor rỗng cho Firebase
    public Course() {}

    public Course(String id, String dayOfWeek, String timeOfCourse, int capacity, int duration,
                  double price, String type, String description) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.timeOfCourse = timeOfCourse;
        this.capacity = capacity;
        this.duration = duration;
        this.price = price;
        this.type = type;
        this.description = description;
    }

    // Getters và Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getTimeOfCourse() { return timeOfCourse; }
    public void setTimeOfCourse(String timeOfCourse) { this.timeOfCourse = timeOfCourse; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
