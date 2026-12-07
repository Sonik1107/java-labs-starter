package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TaskAnalyticsTest {

    private final List<ProjectTask> sampleTasks = List.of(
            new ProjectTask("T-101", "Task A", "backend", TaskStatus.NEW, 8),
            new ProjectTask("T-102", "Task B", "frontend", TaskStatus.IN_PROGRESS, 3),
            new ProjectTask("T-103", "Task C", "backend", TaskStatus.DONE, 5),
            new ProjectTask("T-104", "Task D", "frontend", TaskStatus.NEW, 8),
            new ProjectTask("T-105", "Task E", "devops", TaskStatus.DONE, 2)
    );

    @Test
    void countByStatus() {
        TaskAnalytics analytics = new TaskAnalytics(sampleTasks);
        Map<TaskStatus, Integer> counts = analytics.countByStatus();

        assertEquals(2, counts.get(TaskStatus.NEW));
        assertEquals(1, counts.get(TaskStatus.IN_PROGRESS));
        assertEquals(2, counts.get(TaskStatus.DONE));
        assertEquals(3, counts.size());
    }

    @Test
    void countByStatusEmpty() {
        TaskAnalytics analytics = new TaskAnalytics(List.of());
        Map<TaskStatus, Integer> counts = analytics.countByStatus();

        assertTrue(counts.isEmpty());
    }

    @Test
    void uniqueCategories() {
        TaskAnalytics analytics = new TaskAnalytics(sampleTasks);
        Set<String> categories = analytics.uniqueCategories();

        assertEquals(3, categories.size());
        assertTrue(categories.contains("backend"));
        assertTrue(categories.contains("frontend"));
        assertTrue(categories.contains("devops"));
    }

    @Test
    void uniqueCategoriesPreservesOrder() {
        TaskAnalytics analytics = new TaskAnalytics(sampleTasks);
        Set<String> categories = analytics.uniqueCategories();

        List<String> asList = List.copyOf(categories);
        assertEquals("backend", asList.get(0));
        assertEquals("frontend", asList.get(1));
        assertEquals("devops", asList.get(2));
    }

    @Test
    void sortedByEffortAndId() {
        TaskAnalytics analytics = new TaskAnalytics(sampleTasks);
        List<ProjectTask> sorted = analytics.sortedByEffortAndId();

        assertEquals("T-105", sorted.get(0).getId());
        assertEquals("T-102", sorted.get(1).getId());
        assertEquals("T-103", sorted.get(2).getId());
        assertEquals("T-101", sorted.get(3).getId());
        assertEquals("T-104", sorted.get(4).getId());
    }

    @Test
    void sortedDoesNotMutateOriginal() {
        TaskAnalytics analytics = new TaskAnalytics(sampleTasks);
        List<ProjectTask> sorted = analytics.sortedByEffortAndId();

        assertEquals("T-101", sampleTasks.get(0).getId());
    }

    @Test
    void nullTasksThrows() {
        assertThrows(IllegalArgumentException.class, () -> new TaskAnalytics(null));
    }
}