package com.example.app2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class Edit_task extends AppCompatActivity {

    private EditText taskNameInput;
    private EditText taskDescriptionInput;
    private EditText taskDurationInput;
    private DatePicker taskDeadlinePicker;
    private Button saveButton, deleteButton;

    private int taskIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        //
        taskNameInput = findViewById(R.id.editTaskNameInput);
        taskDescriptionInput = findViewById(R.id.editDescription);
        taskDurationInput = findViewById(R.id.numberPickerDuration); // là EditText kiểu số
        taskDeadlinePicker = findViewById(R.id.datePicker);
        saveButton = findViewById(R.id.editSaveButton);
        deleteButton = findViewById(R.id.editDeleteButton);

        //
        Intent intent = getIntent();
        String taskName = intent.getStringExtra("task_name");
        String taskDescription = intent.getStringExtra("task_description");
        int taskDuration = intent.getIntExtra("task_duration", 0);
        String taskDeadline = intent.getStringExtra("task_deadline");
        taskIndex = intent.getIntExtra("task_index", -1);

        //
        if (taskName != null) taskNameInput.setText(taskName);
        if (taskDescription != null) taskDescriptionInput.setText(taskDescription);
        taskDurationInput.setText(String.valueOf(taskDuration));


        saveButton.setOnClickListener(v -> {
            String newName = taskNameInput.getText().toString().trim();
            String description = taskDescriptionInput.getText().toString().trim();
            String duration = taskDurationInput.getText().toString().trim();

            int day = taskDeadlinePicker.getDayOfMonth();
            int month = taskDeadlinePicker.getMonth() + 1;
            int year = taskDeadlinePicker.getYear();
            String deadline = day + "/" + month + "/" + year;

            Intent result = new Intent();
            result.putExtra("edited_name", newName);
            result.putExtra("edited_description", description);
            result.putExtra("edited_duration", duration);
            result.putExtra("edited_deadline", deadline);
            result.putExtra("edited_index", taskIndex);

            setResult(RESULT_OK, result);
            finish();
        });

        //
        deleteButton.setOnClickListener(v -> {
            Intent result = new Intent();
            result.putExtra("delete_index", taskIndex);
            setResult(RESULT_FIRST_USER, result);
            finish();
        });
    }
}
