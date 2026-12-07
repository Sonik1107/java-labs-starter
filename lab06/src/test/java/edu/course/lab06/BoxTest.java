package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoxTest {

    @Test
    void boxOfString() {
        Box<String> box = new Box<>("hello");
        assertEquals("hello", box.get());

        box.set("world");
        assertEquals("world", box.get());
    }

    @Test
    void boxOfInteger() {
        Box<Integer> box = new Box<>(42);
        assertEquals(42, box.get());

        box.set(100);
        assertEquals(100, box.get());
    }

    @Test
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new Box<>(null));
    }

    @Test
    void setRejectsNull() {
        Box<String> box = new Box<>("value");
        assertThrows(IllegalArgumentException.class, () -> box.set(null));
    }

    @Test
    void boxEquality() {
        Box<String> a = new Box<>("test");
        Box<String> b = new Box<>("test");
        Box<String> c = new Box<>("other");

        assertEquals(a, b);
        assertNotEquals(a, c);
        assertEquals(a.hashCode(), b.hashCode());
    }
}