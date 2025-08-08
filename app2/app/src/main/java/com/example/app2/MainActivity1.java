package com.example.app2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity1 extends AppCompatActivity {

    private ArrayList<Task> taskList;
    private ArrayAdapter<String> adapter;
    private ListView listView;

    private ActivityResultLauncher<Intent> addTaskLauncher;
    private ActivityResultLauncher<Intent> editTaskLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.taskListView);
        Button addButton = findViewById(R.id.addTaskButton);

        taskList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, getTaskSummaries());
        listView.setAdapter(adapter);

        // ✅ FIXED: Use getIntExtra() instead of getStringExtra() for duration
        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        String name = data.getStringExtra("task_name");
                        String description = data.getStringExtra("task_description");

                        int duration = data.getIntExtra("task_duration", -1);
                        if (duration == -1) {
                            Toast.makeText(this, "Duration not received correctly", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String deadline = data.getStringExtra("task_deadline");

                        Task task = new Task(name, description, deadline, duration);
                        taskList.add(task);
                        refreshAdapter();
                    }
                }
        );

        editTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() == null) return;

                    Intent data = result.getData();
                    if (result.getResultCode() == RESULT_OK) {
                        int index = data.getIntExtra("edited_index", -1);
                        String newName = data.getStringExtra("edited_name");
                        String newDescription = data.getStringExtra("edited_description");
                        String newDurationStr = data.getStringExtra("edited_duration");
                        String newDeadline = data.getStringExtra("edited_deadline");

                        int newDuration = 0;
                        try {
                            newDuration = Integer.parseInt(newDurationStr);
                        } catch (NumberFormatException ignored) {}

                        if (index >= 0) {
                            Task updated = new Task(newName, newDescription, newDeadline, newDuration);
                            taskList.set(index, updated);
                            refreshAdapter();
                        }
                    } else if (result.getResultCode() == RESULT_FIRST_USER) {
                        int index = data.getIntExtra("delete_index", -1);
                        if (index >= 0) {
                            taskList.remove(index);
                            refreshAdapter();
                        }
                    }
                }
        );

        addButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity1.this, Add_task.class);
            addTaskLauncher.launch(intent);
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Task task = taskList.get(position);

            String message = "Description: " + task.getDescription() +
                    "\nDuration: " + task.getDuration() + " days" +
                    "\nDeadline: " + task.getDeadline();

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity1.this);
            builder.setTitle(task.getName());
            builder.setMessage(message);

            builder.setPositiveButton("✔ Done", (dialog, which) -> {
                task.setDone(true);
                refreshAdapter();
            });
            builder.setNeutralButton("Edit", (dialog, which) -> {
                Intent intent = new Intent(MainActivity1.this, Edit_task.class);
                intent.putExtra("task_name", task.getName());
                intent.putExtra("task_description", task.getDescription());
                intent.putExtra("task_duration", (task.getDuration()));
                intent.putExtra("task_deadline", task.getDeadline());
                intent.putExtra("task_index", position);
                editTaskLauncher.launch(intent);
            });
            builder.setNegativeButton("🗑 Delete", (dialog, which) -> {
                taskList.remove(position);
                refreshAdapter();
            });

            builder.setCancelable(true);
            builder.show();
        });
    }

    private ArrayList<String> getTaskSummaries() {
        ArrayList<String> summaries = new ArrayList<>();
        for (Task t : taskList) {
            String name = t.getName();
            String status = t.isDone() ? "✔" : "✗";
            summaries.add(status + " " + name);
        }
        return summaries;
    }

    private void refreshAdapter() {
        adapter.clear();
        adapter.addAll(getTaskSummaries());
        adapter.notifyDataSetChanged();
    }
}
