package com.example.yogaadminapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.activity.add.AddCourseActivity;
import com.example.yogaadminapp.activity.detail.DetailCourseActivity;
import com.example.yogaadminapp.firebase.FirebaseCourseManager;
import com.example.yogaadminapp.model.Course;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity1 extends AppCompatActivity {

    private LinearLayout courseContainer;
    private FirebaseCourseManager courseManager;
    private Spinner daySpinner;

    private List<Course> allCourses = new ArrayList<>(); // lưu tất cả courses để filter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main1);

        courseContainer = findViewById(R.id.courseContainer);
        courseManager = new FirebaseCourseManager();

        // Khởi tạo Spinner
        daySpinner = findViewById(R.id.daySpinner);
        ArrayAdapter<String> dayAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Arrays.asList("All", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        );
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(dayAdapter);

        daySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedDay = parent.getItemAtPosition(position).toString();
                filterCourses(selectedDay);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        Button btnAddCourse = findViewById(R.id.btnAddCourse);
        btnAddCourse.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity1.this, AddCourseActivity.class);
            startActivity(intent);
        });

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        courseManager.getCourses(new FirebaseCourseManager.CourseListener() {
            @Override
            public void onSuccess(List<Course> courses) {
                allCourses = courses;
                filterCourses(daySpinner.getSelectedItem().toString()); // filter theo giá trị hiện tại trong Spinner
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity1.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterCourses(String selectedDay) {
        courseContainer.removeAllViews();

        for (Course course : allCourses) {
            if (selectedDay.equals("All") || course.getDayOfWeek().equalsIgnoreCase(selectedDay)) {
                View view = createCourseView(course);
                courseContainer.addView(view);
            }
        }
    }

    private View createCourseView(Course course) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);

        TextView tvType = new TextView(this);
        tvType.setText("Type: " + course.getType());

        TextView tvDay = new TextView(this);
        tvDay.setText("Day: " + course.getDayOfWeek());

        TextView tvTime = new TextView(this);
        tvTime.setText("Time: " + course.getTimeOfCourse());

        TextView tvPrice = new TextView(this);
        tvPrice.setText("Price: $" + course.getPrice());

        TextView tvDesc = new TextView(this);
        tvDesc.setText("Description: " + course.getDescription());

        layout.addView(tvType);
        layout.addView(tvDay);
        layout.addView(tvTime);
        layout.addView(tvPrice);
        layout.addView(tvDesc);

        Button btnSchedule = new Button(this);
        btnSchedule.setText("Schedule");
        btnSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity1.this, ScheduleListActivity.class);
            intent.putExtra("courseId", course.getId());
            startActivity(intent);
        });
        layout.addView(btnSchedule);

        View line = new View(this);
        line.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2));
        line.setBackgroundColor(0xFFCCCCCC);
        layout.addView(line);

        layout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity1.this, DetailCourseActivity.class);
            intent.putExtra("course", course);
            startActivity(intent);
        });

        return layout;
    }
}
