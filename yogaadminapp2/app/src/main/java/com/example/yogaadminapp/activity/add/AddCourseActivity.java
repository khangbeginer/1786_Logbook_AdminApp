package com.example.yogaadminapp.activity.add;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.firebase.FirebaseCourseManager;
import com.example.yogaadminapp.model.Course;

public class AddCourseActivity extends AppCompatActivity {

    Spinner spinnerDay, spinnerTime, spinnerType;
    EditText edtCapacity, edtDuration, edtPrice, edtDescription;
    Button btnSave, btnCancel, btnClear;
    FirebaseCourseManager courseManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_course);

        // Khởi tạo Spinner
        spinnerDay = findViewById(R.id.spinnerDay);
        spinnerTime = findViewById(R.id.spinnerTime);
        spinnerType = findViewById(R.id.spinnerType);

        // Khởi tạo EditText và Button
        edtCapacity = findViewById(R.id.edtCapacity);
        edtDuration = findViewById(R.id.edtDuration);
        edtPrice = findViewById(R.id.edtPrice);
        edtDescription = findViewById(R.id.edtDescription);
        btnSave = findViewById(R.id.btnAdd);
        btnCancel = findViewById(R.id.btnCancel);
        btnClear = findViewById(R.id.btnClear);

        courseManager = new FirebaseCourseManager();

        // Set data cho spinner
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        String[] times = {"08:00", "10:00", "14:00", "16:00", "18:00"};
        String[] types = {"Yoga 1", "Stretching", "Yoga 2"};

        spinnerDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, days));
        spinnerTime.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, times));
        spinnerType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, types));

        // Nút clear
        btnClear.setOnClickListener(v -> edtDescription.setText(""));

        // Nút cancel
        btnCancel.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Cancel?")
                .setMessage("Do you want to cancel and go back?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show());

        // Nút lưu
        btnSave.setOnClickListener(v -> {
            try {
                // Lấy dữ liệu
                String day = spinnerDay.getSelectedItem().toString();
                String time = spinnerTime.getSelectedItem().toString();
                String type = spinnerType.getSelectedItem().toString();
                int capacity = Integer.parseInt(edtCapacity.getText().toString());
                int duration = Integer.parseInt(edtDuration.getText().toString());
                double price = Double.parseDouble(edtPrice.getText().toString());
                String desc = edtDescription.getText().toString();

                // Tạo ID
                String id = courseManager.getNewCourseId(); // bạn cần thêm hàm này vào FirebaseCourseManager

                // Tạo đối tượng course
                Course course = new Course(id, day, time, capacity, duration, price, type, desc);

                // Gửi lên Firebase
                courseManager.addCourse(course, new FirebaseCourseManager.CourseListener() {
                    @Override
                    public void onSuccess(java.util.List<Course> courses) {
                        new AlertDialog.Builder(AddCourseActivity.this)
                                .setMessage("Course added successfully!")
                                .setPositiveButton("OK", (dialog, which) -> {
                                    dialog.dismiss();
                                    finish(); // quay về
                                })
                                .setCancelable(false)
                                .show();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(AddCourseActivity.this, "Error: " + message, Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                new AlertDialog.Builder(this)
                        .setMessage("Please check your input!")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}
