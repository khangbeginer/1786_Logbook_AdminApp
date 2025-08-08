package com.example.app2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class Add_task extends AppCompatActivity {
    EditText taskNameInput, descriptionInput, durationInput;
    DatePicker deadlinePicker;
    Button saveButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_add_task);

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
                Toast.makeText(this, "All fields must be filled", Toast.LENGTH_SHORT).show();
                return;
            }

            int duration = Integer.parseInt(durationStr);
            int day = deadlinePicker.getDayOfMonth();
            int month = deadlinePicker.getMonth() + 1;
            int year = deadlinePicker.getYear();
            String deadline = day + "/" + month + "/" + year;

            Intent resultIntent = new Intent();
            resultIntent.putExtra("task_name", name);
            resultIntent.putExtra("task_description", description);
            resultIntent.putExtra("task_duration", duration);
            resultIntent.putExtra("task_deadline", deadline);

            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }
}
