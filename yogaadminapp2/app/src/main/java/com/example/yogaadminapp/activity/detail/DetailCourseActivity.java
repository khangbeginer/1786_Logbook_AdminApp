package com.example.yogaadminapp.activity.detail;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.activity.edit.EditCourseActivity;
import com.example.yogaadminapp.firebase.FirebaseCourseManager;
import com.example.yogaadminapp.model.Course;

import java.util.List;

public class DetailCourseActivity extends AppCompatActivity {

    TextView tvId, tvType, tvDay, tvTime, tvPrice, tvDuration, tvCapacity, tvDescription;
    Button btnEdit, btnDelete, btnReturn;
    FirebaseCourseManager courseManager;
    Course course;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_detail);

        tvId = findViewById(R.id.tvId);
        tvType = findViewById(R.id.tvType);
        tvDay = findViewById(R.id.tvDay);
        tvTime = findViewById(R.id.tvTime);
        tvPrice = findViewById(R.id.tvPrice);
        tvDuration = findViewById(R.id.tvDuration);
        tvCapacity = findViewById(R.id.tvCapacity);
        tvDescription = findViewById(R.id.tvDescription);
        btnReturn = findViewById(R.id.btnReturn);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        courseManager = new FirebaseCourseManager();

        // Nhận dữ liệu course từ Intent
        course = (Course) getIntent().getSerializableExtra("course");

        if (course != null) {
            tvId.setText("ID: " + course.getId());
            tvType.setText("Type: " + course.getType());
            tvDay.setText("Day: " + course.getDayOfWeek());
            tvTime.setText("Time: " + course.getTimeOfCourse());
            tvPrice.setText("Price: $" + course.getPrice());
            tvDuration.setText("Duration: " + course.getDuration() + " hrs");
            tvCapacity.setText("Capacity: " + course.getCapacity());
            tvDescription.setText("Description: " + course.getDescription());
        }

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditCourseActivity.class);
            intent.putExtra("course", course);
            startActivity(intent);
        });

        btnReturn.setOnClickListener(v -> {
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete this course?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        courseManager.deleteCourse(course.getId(), new FirebaseCourseManager.CourseListener() {
                            @Override
                            public void onSuccess(java.util.List<Course> courses) {
                                Toast.makeText(DetailCourseActivity.this, "Course deleted", Toast.LENGTH_SHORT).show();
                                finish(); // trở về MainActivity1
                            }

                            @Override
                            public void onError(String message) {
                                Toast.makeText(DetailCourseActivity.this, message, Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (course != null) {
            loadCourseData(course.getId());
        }
    }

    private void displayCourseInfo() {
        tvId.setText("ID: " + course.getId());
        tvType.setText("Type: " + course.getType());
        tvDay.setText("Day: " + course.getDayOfWeek());
        tvTime.setText("Time: " + course.getTimeOfCourse());
        tvPrice.setText("Price: $" + course.getPrice());
        tvDuration.setText("Duration: " + course.getDuration() + " hrs");
        tvCapacity.setText("Capacity: " + course.getCapacity());
        tvDescription.setText("Description: " + course.getDescription());
    }

    private void loadCourseData(String courseId) {
        courseManager.getCourses(new FirebaseCourseManager.CourseListener() {
            @Override
            public void onSuccess(List<Course> courses) {
                for (Course c : courses) {
                    if (c.getId().equals(courseId)) {
                        course = c;
                        displayCourseInfo();
                        break;
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(DetailCourseActivity.this, "Failed to reload data: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

}
