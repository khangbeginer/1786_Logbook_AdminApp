package com.example.yogaadminapp.firebase;

import androidx.annotation.NonNull;

import com.example.yogaadminapp.model.Course;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseCourseManager {

    private final DatabaseReference courseRef;

    public FirebaseCourseManager() {
        FirebaseDatabase db = FirebaseDatabase.getInstance();
        courseRef = db.getReference("courses");
    }

    public interface CourseListener {
        void onSuccess(List<Course> courses);
        void onError(String message);
    }

    public String getNewCourseId() {
        return FirebaseDatabase.getInstance().getReference("courses").push().getKey();
    }

    public void getCourses(CourseListener listener) {
        courseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Course> list = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Course course = child.getValue(Course.class);
                    if (course != null) list.add(course);
                }
                listener.onSuccess(list);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onError(error.getMessage());
            }
        });
    }

    public void deleteCourse(String courseId, CourseListener listener) {
        courseRef.child(courseId).removeValue()
                .addOnSuccessListener(unused -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void addCourse(Course course, CourseListener listener) {
        String id = courseRef.push().getKey();
        course.setId(id);
        courseRef.child(id).setValue(course)
                .addOnSuccessListener(unused -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public void updateCourse(Course course, CourseListener listener) {
        courseRef.child(course.getId()).setValue(course)
                .addOnSuccessListener(unused -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }



}
