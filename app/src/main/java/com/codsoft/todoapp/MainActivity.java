package com.codsoft.todoapp;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codsoft.todoapp.adapter.TaskAdapter;
import com.codsoft.todoapp.db.DatabaseHelper;
import com.codsoft.todoapp.model.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.TaskActionListener {

    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Task> taskList;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.tvEmpty);
        FloatingActionButton fab = findViewById(R.id.fab);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadTasks();

        fab.setOnClickListener(v -> showTaskDialog(null));
    }

    private void loadTasks() {
        taskList = dbHelper.getAllTasks();
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);
        emptyView.setVisibility(taskList.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showTaskDialog(Task existingTask) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(existingTask == null ? "Add Task" : "Edit Task");

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_task, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etDesc = dialogView.findViewById(R.id.etDescription);
        EditText etDueDate = dialogView.findViewById(R.id.etDueDate);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinnerPriority);

        String[] priorities = {"Low", "Medium", "High"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, priorities);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(spinnerAdapter);

        if (existingTask != null) {
            etTitle.setText(existingTask.getTitle());
            etDesc.setText(existingTask.getDescription());
            etDueDate.setText(existingTask.getDueDate());
            spinnerPriority.setSelection(existingTask.getPriority() - 1);
        }

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            Task task = existingTask != null ? existingTask : new Task();
            task.setTitle(title);
            task.setDescription(etDesc.getText().toString().trim());
            task.setDueDate(etDueDate.getText().toString().trim());
            task.setPriority(spinnerPriority.getSelectedItemPosition() + 1);

            if (existingTask == null) {
                dbHelper.insertTask(task);
            } else {
                dbHelper.updateTask(task);
            }
            loadTasks();
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onEdit(Task task) {
        showTaskDialog(task);
    }

    @Override
    public void onDelete(Task task) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete \"" + task.getTitle() + "\"?")
            .setPositiveButton("Delete", (d, w) -> {
                dbHelper.deleteTask(task.getId());
                loadTasks();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onToggleComplete(Task task) {
        task.setCompleted(!task.isCompleted());
        dbHelper.updateTask(task);
        loadTasks();
    }
}
