package com.codsoft.todoapp.model;

public class Task {
    private int id;
    private String title;
    private String description;
    private int priority; // 1=Low, 2=Medium, 3=High
    private String dueDate;
    private boolean completed;

    public Task() {}

    public Task(String title, String description, int priority, String dueDate) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
        this.completed = false;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public String getPriorityLabel() {
        switch (priority) {
            case 3: return "High";
            case 2: return "Medium";
            default: return "Low";
        }
    }
}
