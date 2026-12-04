package com.example.studenttaskmanager.model;

import java.io.Serializable;

public class Task implements Serializable {
    private long id;
    private String title;
    private String description;
    private String category;   // Study, Assignment, Project, Exam, Personal, Other
    private String priority;   // High, Medium, Low
    private String dueDate;    // YYYY-MM-DD
    private String dueTime;    // e.g. "05:00 PM"
    private String reminder;   // e.g. "30 mins before"
    private String subject;    // e.g. "CS204", "MATH101", "PHYS301"
    private boolean isCompleted;
    private long createdAt;

    public Task() {
        this.createdAt = System.currentTimeMillis();
        this.category = "Assignment";
        this.priority = "Medium";
        this.subject = "General";
        this.isCompleted = false;
    }

    public Task(String title, String description, String category, String priority,
                String dueDate, String dueTime, String reminder, boolean isCompleted) {
        this(title, description, category, "General", priority, dueDate, dueTime, reminder, isCompleted);
    }

    public Task(String title, String description, String category, String subject, String priority,
                String dueDate, String dueTime, String reminder, boolean isCompleted) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.subject = subject;
        this.priority = priority;
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        this.reminder = reminder;
        this.isCompleted = isCompleted;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title != null ? title : ""; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description != null ? description : ""; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category != null ? category : "Assignment"; }
    public void setCategory(String category) { this.category = category; }

    public String getSubject() { return subject != null ? subject : "General"; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getPriority() { return priority != null ? priority : "Medium"; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getDueDate() { return dueDate != null ? dueDate : ""; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getDueTime() { return dueTime != null ? dueTime : ""; }
    public void setDueTime(String dueTime) { this.dueTime = dueTime; }

    public String getReminder() { return reminder != null ? reminder : "30 mins before"; }
    public void setReminder(String reminder) { this.reminder = reminder; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
