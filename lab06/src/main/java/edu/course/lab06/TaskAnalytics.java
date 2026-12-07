package edu.course.lab06;

import java.util.*;

public final class TaskAnalytics {

    private final List<ProjectTask> tasks;

    public TaskAnalytics(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        this.tasks = new ArrayList<>(tasks);
    }

    public Map<TaskStatus, Integer> countByStatus() {
        Map<TaskStatus, Integer> result = new HashMap<>();
        for (ProjectTask task : tasks) {
            TaskStatus status = task.getStatus();
            result.put(status, result.getOrDefault(status, 0) + 1);
        }
        return result;
    }

    public Set<String> uniqueCategories() {
        Set<String> result = new LinkedHashSet<>();
        for (ProjectTask task : tasks) {
            result.add(task.getCategory());
        }
        return result;
    }

    public List<ProjectTask> sortedByEffortAndId() {
        List<ProjectTask> result = new ArrayList<>(tasks);
        result.sort(Comparator
                .comparingInt(ProjectTask::getEstimatedHours)
                .thenComparing(ProjectTask::getId));
        return result;
    }
}