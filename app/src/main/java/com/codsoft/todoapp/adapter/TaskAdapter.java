package com.codsoft.todoapp.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.codsoft.todoapp.R;
import com.codsoft.todoapp.model.Task;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<Task> tasks;
    private final TaskActionListener listener;

    public interface TaskActionListener {
        void onEdit(Task task);
        void onDelete(Task task);
        void onToggleComplete(Task task);
    }

    public TaskAdapter(List<Task> tasks, TaskActionListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDescription.setText(task.getDescription());
        holder.tvDueDate.setText(task.getDueDate().isEmpty() ? "" : "Due: " + task.getDueDate());
        holder.cbCompleted.setChecked(task.isCompleted());

        // Priority color indicator
        int color;
        switch (task.getPriority()) {
            case 3: color = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_high); break;
            case 2: color = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_medium); break;
            default: color = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_low);
        }
        holder.priorityIndicator.setBackgroundColor(color);
        holder.tvPriority.setText(task.getPriorityLabel());

        // Strikethrough if completed
        if (task.isCompleted()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.5f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(1.0f);
        }

        holder.cbCompleted.setOnClickListener(v -> listener.onToggleComplete(task));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvDueDate, tvPriority;
        CheckBox cbCompleted;
        ImageButton btnEdit, btnDelete;
        View priorityIndicator;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            priorityIndicator = itemView.findViewById(R.id.priorityIndicator);
        }
    }
}
