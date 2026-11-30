package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {

    private static final String EXPECTED_HEADER = "id;title;category;estimatedHours;status";
    private static final int EXPECTED_FIELDS = 5;

    public LoadResult load(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Путь не может быть пустым");
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        List<ProjectTask> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        if (lines.isEmpty()) {
            errors.add(new ValidationError(1, "header", "Файл пуст, отсутствует заголовок"));
            return new LoadResult(tasks, errors);
        }

        String header = lines.get(0).trim();
        if (!header.equals(EXPECTED_HEADER)) {
            errors.add(new ValidationError(1, "header",
                    "Ожидался заголовок '" + EXPECTED_HEADER + "', получено '" + header + "'"));
            return new LoadResult(tasks, errors);
        }

        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            int lineNumber = i + 1;

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] fields = line.split(";", -1);

            if (fields.length != EXPECTED_FIELDS) {
                errors.add(new ValidationError(lineNumber, "columns",
                        "Ожидалось " + EXPECTED_FIELDS + " полей, получено " + fields.length));
                continue;
            }

            String id = fields[0].trim();
            String title = fields[1].trim();
            String category = fields[2].trim();
            String hoursStr = fields[3].trim();
            String statusStr = fields[4].trim();

            boolean rowValid = true;

            if (id.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "id", "Поле id пустое"));
                rowValid = false;
            }
            if (title.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "title", "Поле title пустое"));
                rowValid = false;
            }
            if (category.isEmpty()) {
                errors.add(new ValidationError(lineNumber, "category", "Поле category пустое"));
                rowValid = false;
            }

            int hours = 0;
            try {
                hours = Integer.parseInt(hoursStr);
                if (hours < 0) {
                    errors.add(new ValidationError(lineNumber, "estimatedHours",
                            "Отрицательное число часов: " + hours));
                    rowValid = false;
                }
            } catch (NumberFormatException e) {
                errors.add(new ValidationError(lineNumber, "estimatedHours",
                        "Неверное число: '" + hoursStr + "'"));
                rowValid = false;
            }

            TaskStatus status = null;
            try {
                status = TaskStatus.valueOf(statusStr);
            } catch (IllegalArgumentException | NullPointerException e) {
                errors.add(new ValidationError(lineNumber, "status",
                        "Неизвестный статус: '" + statusStr + "'"));
                rowValid = false;
            }

            if (rowValid) {
                tasks.add(new ProjectTask(id, title, category, status, hours));
            }
        }

        return new LoadResult(tasks, errors);
    }
}