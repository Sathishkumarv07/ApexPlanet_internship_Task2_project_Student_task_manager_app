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
}
