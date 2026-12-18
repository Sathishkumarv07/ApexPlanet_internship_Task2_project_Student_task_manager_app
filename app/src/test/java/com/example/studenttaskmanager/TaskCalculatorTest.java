package com.example.studenttaskmanager;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import com.example.studenttaskmanager.util.TaskCalculator;

public class TaskCalculatorTest {

    @Test
    public void testProgressCalculation() {
        int result = TaskCalculator.calculateProgress(5, 10);
        assertEquals(50, result);
    }

    @Test
    public void testZeroTasks() {
        int result = TaskCalculator.calculateProgress(0, 0);
        assertEquals(0, result);
    }

    @Test
    public void testAllTasksCompleted() {
        int result = TaskCalculator.calculateProgress(10, 10);
        assertEquals(100, result);
    }
}
