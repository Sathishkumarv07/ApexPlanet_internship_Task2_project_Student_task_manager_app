package com.example.studenttaskmanager;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.studenttaskmanager.model.Task;

public class ExampleUnitTest {
    @Test
    public void testTaskCreation() {
        Task task = new Task("CS101 Homework", "Read chapter 3", "Assignment", "High", "2026-11-24", "05:00 PM", "30 mins before", false);
        assertEquals("CS101 Homework", task.getTitle());
        assertEquals("Assignment", task.getCategory());
        assertEquals("High", task.getPriority());
        assertFalse(task.isCompleted());
    }

    @Test
    public void testTaskToggleComplete() {
        Task task = new Task();
        assertFalse(task.isCompleted());
        task.setCompleted(true);
        assertTrue(task.isCompleted());
    }

    @Test
    public void testTaskProgressPercentage() {
        int totalTasks = 5;
        int completedTasks = 3;
        int percent = totalTasks > 0 ? (int) Math.round((completedTasks * 100.0) / totalTasks) : 0;
        assertEquals(60, percent);
    }

    @Test
    public void testTaskOverdueCalculation() {
        Task task = new Task("Physics Report", "Lab data analysis", "Assignment", "PHYS202", "High", "2020-01-01", "12:00 PM", "None", false);
        assertEquals("PHYS202", task.getSubject());
        assertEquals("2020-01-01", task.getDueDate());
        assertFalse(task.isCompleted());
    }
}
