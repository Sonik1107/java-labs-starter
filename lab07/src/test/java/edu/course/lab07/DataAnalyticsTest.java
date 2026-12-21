package edu.course.lab07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private DataAnalytics analytics;
    private List<ProjectTask> tasks;

    @BeforeEach
    void setUp() {
        analytics = new DataAnalytics();
        tasks = new ArrayList<>(List.of(
                new ProjectTask("T-1", "Task 1", TaskStatus.NEW, 8, "backend"),
                new ProjectTask("T-2", "Task 2", TaskStatus.IN_PROCESS, 3, "frontend"),
                new ProjectTask("T-3", "Task 3", TaskStatus.DONE, 8, "Backend"),
                new ProjectTask("T-4", "Task 4", TaskStatus.NEW, 1, "devops"),
                new ProjectTask("T-5", "Task 5", TaskStatus.NEW, 3, "frontend")
        ));
    }

    @Test
    void filterByStatusEmptyResult() {
        List<ProjectTask> result = analytics.filterByStatus(tasks, TaskStatus.IN_PROCESS);
        assertEquals(1, result.size());
        assertEquals("T-2", result.get(0).getId());
    }

    @Test
    void filterByStatusMultipleMatches() {
        List<ProjectTask> result = analytics.filterByStatus(tasks, TaskStatus.NEW);
        assertEquals(3, result.size());
    }

    @Test
    void filterByStatusNoMatches() {
        List<ProjectTask> result = analytics.filterByStatus(
                List.of(new ProjectTask("T-1", "A", TaskStatus.DONE, 1, "cat")),
                TaskStatus.NEW);
        assertTrue(result.isEmpty());
    }

    @Test
    void sortedUniqueCategoriesNormalizesAndSorts() {
        List<String> result = analytics.sortedUniqueCategories(tasks);
        assertEquals(List.of("backend", "devops", "frontend"), result);
    }

    @Test
    void sortedUniqueCategoriesEmptyList() {
        List<String> result = analytics.sortedUniqueCategories(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void sortedUniqueCategoriesSingleElement() {
        List<String> result = analytics.sortedUniqueCategories(
                List.of(new ProjectTask("T-1", "A", TaskStatus.NEW, 1, "  Backend  ")));
        assertEquals(List.of("backend"), result);
    }

    @Test
    void countByCategoryGroupsCorrectly() {
        Map<String, Long> result = analytics.countByCategory(tasks);
        assertEquals(2L, result.get("backend"));
        assertEquals(2L, result.get("frontend"));
        assertEquals(1L, result.get("devops"));
        assertEquals(3, result.size());
    }

    @Test
    void countByCategoryEmptyList() {
        Map<String, Long> result = analytics.countByCategory(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void maxByEffortFindsMaximum() {
        Optional<ProjectTask> result = analytics.maxByEffort(tasks);
        assertTrue(result.isPresent());
        assertEquals(8, result.get().getEstimatedHours());
    }

    @Test
    void maxByEffortEmptyListReturnsEmpty() {
        Optional<ProjectTask> result = analytics.maxByEffort(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void maxByEffortSingleElement() {
        Optional<ProjectTask> result = analytics.maxByEffort(
                List.of(new ProjectTask("T-1", "A", TaskStatus.NEW, 5, "cat")));
        assertTrue(result.isPresent());
        assertEquals("T-1", result.get().getId());
    }

    @Test
    void sortedByEffortThenId() {
        List<ProjectTask> result = analytics.sortedByEffortThenId(tasks);
        assertEquals("T-4", result.get(0).getId());
        assertEquals("T-2", result.get(1).getId());
        assertEquals("T-5", result.get(2).getId());
        assertEquals("T-1", result.get(3).getId());
        assertEquals("T-3", result.get(4).getId());
    }

    @Test
    void sortedByEffortThenIdEmptyList() {
        List<ProjectTask> result = analytics.sortedByEffortThenId(List.of());
        assertTrue(result.isEmpty());
    }

    @Test
    void sortedByEffortThenIdEqualKeys() {
        List<ProjectTask> same = List.of(
                new ProjectTask("T-3", "C", TaskStatus.NEW, 5, "cat"),
                new ProjectTask("T-1", "A", TaskStatus.NEW, 5, "cat"),
                new ProjectTask("T-2", "B", TaskStatus.NEW, 5, "cat")
        );
        List<ProjectTask> result = analytics.sortedByEffortThenId(same);
        assertEquals("T-1", result.get(0).getId());
        assertEquals("T-2", result.get(1).getId());
        assertEquals("T-3", result.get(2).getId());
    }

    @Test
    void inputListNotMutated() {
        List<ProjectTask> snapshot = new ArrayList<>(tasks);

        analytics.filterByStatus(tasks, TaskStatus.NEW);
        analytics.sortedUniqueCategories(tasks);
        analytics.countByCategory(tasks);
        analytics.maxByEffort(tasks);
        analytics.sortedByEffortThenId(tasks);

        assertEquals(snapshot, tasks);
    }

    @Test
    void inputListNotMutatedAfterSort() {
        List<ProjectTask> original = new ArrayList<>(List.of(
                new ProjectTask("T-2", "B", TaskStatus.NEW, 5, "cat"),
                new ProjectTask("T-1", "A", TaskStatus.NEW, 1, "cat")
        ));
        List<ProjectTask> snapshot = new ArrayList<>(original);

        analytics.sortedByEffortThenId(original);

        assertEquals(snapshot, original);
    }

    @Test
    void nullListThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> analytics.filterByStatus(null, TaskStatus.NEW));
        assertThrows(IllegalArgumentException.class,
                () -> analytics.sortedUniqueCategories(null));
        assertThrows(IllegalArgumentException.class,
                () -> analytics.countByCategory(null));
        assertThrows(IllegalArgumentException.class,
                () -> analytics.maxByEffort(null));
        assertThrows(IllegalArgumentException.class,
                () -> analytics.sortedByEffortThenId(null));
    }
}