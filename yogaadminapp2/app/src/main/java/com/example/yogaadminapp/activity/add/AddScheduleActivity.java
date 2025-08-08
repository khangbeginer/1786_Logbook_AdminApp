package com.example.yogaadminapp.activity.add;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.firebase.FirebaseScheduleManager;
import com.example.yogaadminapp.model.Schedule;

import java.util.Calendar;

public class AddScheduleActivity extends AppCompatActivity {

    private EditText edtTeacher, edtComment;
    private TextView tvSelectDateTime;
    private Button btnSave;
    private FirebaseScheduleManager scheduleManager;

    private String selectedDateTime = ""; // Global để lưu chuỗi ngày giờ

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_schedule);

        // Khởi tạo view
        tvSelectDateTime = findViewById(R.id.tvSelectDateTime);
        edtTeacher = findViewById(R.id.edtTeacher);
        edtComment = findViewById(R.id.edtComment);
        btnSave = findViewById(R.id.btnSave);
        scheduleManager = new FirebaseScheduleManager();

        String courseId = getIntent().getStringExtra("courseId");

        // Khi click vào text chọn thời gian
        tvSelectDateTime.setOnClickListener(v -> showDateTimePicker());

        btnSave.setOnClickListener(v -> {
            String teacher = edtTeacher.getText().toString().trim();
            String comment = edtComment.getText().toString().trim();

            if (selectedDateTime.isEmpty() || teacher.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String scheduleId = scheduleManager.getNewScheduleId();
            Schedule schedule = new Schedule(scheduleId, courseId, selectedDateTime, teacher, comment);

            scheduleManager.addSchedule(schedule, new FirebaseScheduleManager.ScheduleListener() {
                @Override
                public void onSuccess(java.util.List<Schedule> list) {
                    Toast.makeText(AddScheduleActivity.this, "Added successfully!", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(AddScheduleActivity.this, "Error: " + message, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // Hàm mở dialog chọn ngày và giờ
    private void showDateTimePicker() {
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    tvSelectDateTime.setText("Selected: " + selectedDateTime);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }
}
