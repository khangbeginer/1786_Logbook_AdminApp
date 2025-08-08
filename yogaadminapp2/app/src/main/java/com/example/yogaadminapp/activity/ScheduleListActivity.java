package com.example.yogaadminapp.activity;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.activity.add.AddScheduleActivity;
import com.example.yogaadminapp.activity.edit.EditScheduleActivity;
import com.example.yogaadminapp.firebase.FirebaseScheduleManager;
import com.example.yogaadminapp.model.Schedule;

import java.util.ArrayList;
import java.util.List;

public class ScheduleListActivity extends AppCompatActivity {

    private LinearLayout scheduleContainer;
    private FirebaseScheduleManager scheduleManager;
    private Button btnAddSchedule, btnReturn;
    private String courseId;
    private static final int ADD_SCHEDULE_REQUEST = 101;
    private EditText edtSearchTeacher;
    private List<Schedule> allSchedules = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule_list);

        scheduleContainer = findViewById(R.id.ScheduleContainer);
        scheduleManager = new FirebaseScheduleManager();
        btnAddSchedule = findViewById(R.id.btnAddSchedule);
        btnReturn = findViewById(R.id.btnReturn);
        courseId = getIntent().getStringExtra("courseId");

        edtSearchTeacher = findViewById(R.id.edtSearchTeacher);
        edtSearchTeacher.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterSchedules(s.toString());
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
        });



        btnReturn.setOnClickListener(v -> {
            finish();
        });

        btnAddSchedule.setOnClickListener(v -> {
            Intent intent = new Intent(ScheduleListActivity.this, AddScheduleActivity.class);
            intent.putExtra("courseId", courseId);
            startActivityForResult(intent, ADD_SCHEDULE_REQUEST);
        });

        loadSchedules();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_SCHEDULE_REQUEST && resultCode == RESULT_OK) {
            loadSchedules();
        }
    }

    private void loadSchedules() {
        scheduleManager.getSchedulesByCourseId(courseId, new FirebaseScheduleManager.ScheduleListener() {
            @Override
            public void onSuccess(List<Schedule> schedules) {
                allSchedules = schedules;
                filterSchedules(edtSearchTeacher.getText().toString()); // lọc theo từ khoá hiện tại
            }


            @Override
            public void onError(String message) {
                Toast.makeText(ScheduleListActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void filterSchedules(String query) {
        scheduleContainer.removeAllViews();
        for (Schedule s : allSchedules) {
            if (s.getTeacher().toLowerCase().contains(query.toLowerCase())) {
                addScheduleToLayout(s);
            }
        }
    }

    private void addScheduleToLayout(Schedule schedule) {
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setPadding(20, 20, 20, 20);
        itemLayout.setBackgroundColor(Color.parseColor("#F0F0F0"));

        TextView tvDate = new TextView(this);
        tvDate.setText("Date: " + schedule.getDate());
        itemLayout.addView(tvDate);

        TextView tvTeacher = new TextView(this);
        tvTeacher.setText("Teacher: " + schedule.getTeacher());
        itemLayout.addView(tvTeacher);

        TextView tvComments = new TextView(this);
        tvComments.setText("Comments: " + schedule.getComments());
        itemLayout.addView(tvComments);

        // View Details Button
        Button btnViewDetails = new Button(this);
        btnViewDetails.setText("View Details");
        btnViewDetails.setOnClickListener(v -> showScheduleDialog(schedule));
        itemLayout.addView(btnViewDetails);

        // Divider
        View divider = new View(this);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 2);
        dividerParams.setMargins(0, 20, 0, 20);
        divider.setLayoutParams(dividerParams);
        divider.setBackgroundColor(Color.GRAY);

        scheduleContainer.addView(itemLayout);
        scheduleContainer.addView(divider);
    }

    private void showScheduleDialog(Schedule schedule) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Schedule Details")
                .setMessage("Date: " + schedule.getDate()
                        + "\nTeacher: " + schedule.getTeacher()
                        + "\nComments: " + schedule.getComments())
                .setPositiveButton("Edit", (dialog, which) -> {
                    Intent intent = new Intent(ScheduleListActivity.this, EditScheduleActivity.class);
                    intent.putExtra("scheduleId", schedule.getId());
                    intent.putExtra("courseId", schedule.getCourseId());
                    startActivity(intent);
                })
                .setNegativeButton("Delete", (dialog, which) -> confirmDelete(schedule))
                .setNeutralButton("Close", null)
                .show();
    }

    private void confirmDelete(Schedule schedule) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Are you sure you want to delete this schedule?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    scheduleManager.deleteSchedule(schedule.getId(), new FirebaseScheduleManager.ScheduleListener() {
                        @Override
                        public void onSuccess(List<Schedule> list) {
                            Toast.makeText(ScheduleListActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                            loadSchedules();
                        }

                        @Override
                        public void onError(String message) {
                            Toast.makeText(ScheduleListActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("No", null)
                .show();
    }
}
