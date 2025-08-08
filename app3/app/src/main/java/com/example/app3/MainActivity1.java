package com.example.app3;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity1 extends AppCompatActivity {

    private ArrayAdapter<String> adapter;
    private ListView listView;
    private DatabaseHelper dbHelper;

    private ActivityResultLauncher<Intent> addTaskLauncher;
    private ActivityResultLauncher<Intent> editTaskLauncher;

    private ArrayList<Integer> taskIds; // Để ánh xạ từ ListView -> ID trong DB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.taskListView);
        Button addButton = findViewById(R.id.addTaskButton);
        dbHelper = new DatabaseHelper(this);

        taskIds = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1);
        listView.setAdapter(adapter);

        loadDataFromDatabase();

        // Mở form thêm task
        addTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK ) {
                        loadDataFromDatabase();
                    }
                }
        );

        // Mở form sửa task
        editTaskLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getData() == null) return;

                    Intent data = result.getData();
                    int id = data.getIntExtra("edited_id", -1);

                    if (result.getResultCode() == RESULT_OK) {
                        String newName = data.getStringExtra("edited_name");
                        String newDescription = data.getStringExtra("edited_description");
                        String newDeadline = data.getStringExtra("edited_deadline");
                        int newDuration = Integer.parseInt(data.getStringExtra("edited_duration"));

                        dbHelper.updateTask(id, newName, newDescription, newDeadline, newDuration);
                        loadDataFromDatabase();
                    } else if (result.getResultCode() == RESULT_FIRST_USER) {
                        dbHelper.deleteTask(id);
                        loadDataFromDatabase();
                    }
                }
        );

        // Xử lý nút thêm
        addButton.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity1.this, Add_task.class);
            addTaskLauncher.launch(intent);
        });

        // Bấm vào 1 task
        listView.setOnItemClickListener((parent, view, position, id) -> {
            int taskId = taskIds.get(position);
            Cursor cursor = dbHelper.getTaskById(taskId);
            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                String deadline = cursor.getString(cursor.getColumnIndexOrThrow("deadline"));
                int duration = cursor.getInt(cursor.getColumnIndexOrThrow("duration"));

                AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity1.this);
                builder.setTitle(name);
                builder.setMessage("Description: " + description + "\nDuration: " + duration + " days\nDeadline: " + deadline);

                builder.setPositiveButton("✔ Done", (dialog1, which) -> {
                    // Chưa có cột isDone → bỏ qua hoặc thêm
                    Toast.makeText(this, "Marked as done (not implemented)", Toast.LENGTH_SHORT).show();
                });

                builder.setNeutralButton("Edit", (dialog, which) -> {
                    Intent intent = new Intent(MainActivity1.this, Edit_task.class);
                    intent.putExtra("task_id", taskId);
                    intent.putExtra("task_name", name);
                    intent.putExtra("task_description", description);
                    intent.putExtra("task_duration", duration);
                    intent.putExtra("task_deadline", deadline);
                    editTaskLauncher.launch(intent);
                });

                builder.setNegativeButton("🗑 Delete", (dialog, which) -> {
                    dbHelper.deleteTask(taskId);
                    loadDataFromDatabase();
                });

                builder.setCancelable(true);
                builder.show();
            }
            cursor.close();
        });
    }

    private void loadDataFromDatabase() {
        adapter.clear();
        taskIds.clear();

        Cursor cursor = dbHelper.getAllTasks();
        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));

            taskIds.add(id);
            adapter.add("✗ " + name); // bạn có thể thêm isDone nếu có
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}
