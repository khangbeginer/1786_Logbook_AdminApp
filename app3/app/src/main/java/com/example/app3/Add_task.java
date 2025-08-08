package com.example.app3;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class Add_task extends AppCompatActivity {
    EditText taskNameInput, descriptionInput, durationInput;
    DatePicker deadlinePicker;
    Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_add_task);
        DatabaseHelper dbHelper = new DatabaseHelper(this);

        taskNameInput = findViewById(R.id.taskNameInput);
        descriptionInput = findViewById(R.id.taskDescriptionInput);
        durationInput = findViewById(R.id.taskDurationInput);
        deadlinePicker = findViewById(R.id.taskDeadlinePicker);
        saveButton = findViewById(R.id.saveButton);

        saveButton.setOnClickListener(view -> {
            String name = taskNameInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();
            String durationStr = durationInput.getText().toString().trim();

            if (name.isEmpty() || description.isEmpty() || durationStr.isEmpty()) {
                new AlertDialog.Builder(Add_task.this)
                        .setMessage("Remember: Name, Description, Duration can not be empty")
                        .setPositiveButton("OK", (dialog, which) -> {
                            // press ok to keep editing
                            dialog.dismiss();
                        })
                        .setCancelable(false)
                        .show();
                return;
            }

            int duration = Integer.parseInt(durationStr);
            int day = deadlinePicker.getDayOfMonth();
            int month = deadlinePicker.getMonth() + 1;
            int year = deadlinePicker.getYear();
            String deadline = day + "/" + month + "/" + year;

            ///  dong luu vao database sqlite (quantrong)
            dbHelper.insertTask(name, description, deadline, duration);

            setResult(RESULT_OK);

            finish();
        });
    }
}
