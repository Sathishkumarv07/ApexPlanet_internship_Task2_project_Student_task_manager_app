package com.example.studenttaskmanager.model;

import java.util.List;

public class CalendarDay {
    private final String dateString; // yyyy-MM-dd
    private final int dayOfMonth;
    private final boolean isCurrentMonth;
    private boolean isSelected;
    private final boolean isToday;
    private final List<Task> tasks;

    public CalendarDay(String dateString, int dayOfMonth, boolean isCurrentMonth, boolean isSelected, boolean isToday, List<Task> tasks) {
        this.dateString = dateString;
        this.dayOfMonth = dayOfMonth;
        this.isCurrentMonth = isCurrentMonth;
        this.isSelected = isSelected;
        this.isToday = isToday;
        this.tasks = tasks;
    }

    public String getDateString() {
        return dateString;
    }

    public int getDayOfMonth() {
        return dayOfMonth;
    }

    public boolean isCurrentMonth() {
        return isCurrentMonth;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public boolean isToday() {
        return isToday;
    }

    public List<Task> getTasks() {
        return tasks;
    }
}
