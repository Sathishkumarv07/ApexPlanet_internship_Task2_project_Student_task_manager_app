package com.example.studenttaskmanager.util;

public class TaskCalculator {
    public static int calculateProgress(int completedTasks, int totalTasks) {
        if (totalTasks <= 0) return 0;
        return (int) Math.round((completedTasks * 100.0) / totalTasks);
    }
}
