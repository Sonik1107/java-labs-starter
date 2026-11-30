package edu.course.lab05;

import java.util.Objects;

public final class ValidationError {

    private final int lineNumber;
    private final String field;
    private final String message;

    public ValidationError(int lineNumber, String field, String message) {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException("Номер строки должен быть > 0: " + lineNumber);
        }
        this.lineNumber = lineNumber;
        this.field = Objects.requireNonNull(field, "Поле не может быть пустым");
        this.message = Objects.requireNonNull(message, "Сообщение не может быть пустым");
    }

    public int getLineNumber() { return lineNumber; }
    public String getField()   { return field; }
    public String getMessage() { return message; }
}