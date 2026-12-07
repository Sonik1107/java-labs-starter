package edu.course.lab06;

public final class Box<T> {

    private T value;

    public Box(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Значение не может быть null");
        }
        this.value = value;
    }

    public T get() {
        return value;
    }

    public void set(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Значение не может быть null");
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Box<?> that)) return false;
        return value != null ? value.equals(that.value) : that.value == null;
    }

    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }

    @Override
    public String toString() {
        return "Box{" + value + '}';
    }
}