package com.example.yogaadminapp.activity.edit;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.yogaadminapp.R;
import com.example.yogaadminapp.firebase.FirebaseCourseManager;

import com.example.yogaadminapp.model.Course;

public class EditCourseActivity extends AppCompatActivity {

    EditText edtDay, edtTime, edtCapacity, edtDuration, edtPrice, edtType, edtDescription;
    Button btnUpdate, btnCancel;
    Course course;

    FirebaseCourseManager courseManager;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_course);

        // 1. Ánh xạ
        edtDay = findViewById(R.id.edtDay);
        edtTime = findViewById(R.id.edtTime);
        edtCapacity = findViewById(R.id.edtCapacity);
        edtDuration = findViewById(R.id.edtDuration);
        edtPrice = findViewById(R.id.edtPrice);
        edtType = findViewById(R.id.edtType);
        edtDescription = findViewById(R.id.edtDescription);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);
        // 2. Lấy dữ liệu từ intent
        course = (Course) getIntent().getSerializableExtra("course");

        if (course != null) {
            edtDay.setText(course.dayOfWeek);
            edtTime.setText(course.timeOfCourse);
            edtCapacity.setText(String.valueOf(course.capacity));
            edtDuration.setText(String.valueOf(course.duration));
            edtPrice.setText(String.valueOf(course.price));
            edtType.setText(course.type);
            edtDescription.setText(course.description);
        }





        // 3. Firebase
        courseManager = new FirebaseCourseManager();


        btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Cancel?")
                    .setMessage("Do you want to cancel and go back?")
                    .setPositiveButton("Yes", (dialog, which) -> finish())
                    .setNegativeButton("No", null)
                    .show();
        });



        btnUpdate.setOnClickListener(v -> {
            try {
                course.dayOfWeek = edtDay.getText().toString();
                course.timeOfCourse = edtTime.getText().toString();
                course.capacity = Integer.parseInt(edtCapacity.getText().toString());
                course.duration = Integer.parseInt(edtDuration.getText().toString());
                course.price = Double.parseDouble(edtPrice.getText().toString());
                course.type = edtType.getText().toString();
                course.description = edtDescription.getText().toString();

                courseManager.updateCourse(course, new FirebaseCourseManager.CourseListener() {
                    @Override
                    public void onSuccess(java.util.List<Course> courses) {
                        Toast.makeText(EditCourseActivity.this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();

                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("updated_course", course);
                        setResult(RESULT_OK, resultIntent);

                        finish();
                    }
                    @Override
                    public void onError(String message) {
                        Toast.makeText(EditCourseActivity.this, "Lỗi: " + message, Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
            }




        });


    }


}
