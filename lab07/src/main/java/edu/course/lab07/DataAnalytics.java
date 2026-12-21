package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {
    public List<ProjectTask> filterByStatus(List<ProjectTask> tasks, TaskStatus status) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        if (status == null) {
            throw new IllegalArgumentException("Статус не может быть null");
        }
        return tasks.stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<String> sortedUniqueCategories(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        return tasks.stream()
                .map(ProjectTask::getCategory)
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public Map<String, Long> countByCategory(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> task.getCategory().trim().toLowerCase(),
                        Collectors.counting()
                ));
    }

    public Optional<ProjectTask> maxByEffort(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        return tasks.stream()
                .max(Comparator.comparingInt(ProjectTask::getEstimatedHours));
    }

    public List<ProjectTask> sortedByEffortThenId(List<ProjectTask> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Список задач не может быть null");
        }
        return tasks.stream()
                .sorted(Comparator
                        .comparingInt(ProjectTask::getEstimatedHours)
                        .thenComparing(ProjectTask::getId))
                .collect(Collectors.toList());
    }
}