package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPrepTest {

    @Test
    void filterMapAndSortStrings() {
        List<String> source = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> copy = new ArrayList<>(source);
        List<String> result = source.stream()
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .sorted(Comparator
                        .comparingInt(String::length)
                        .thenComparing(String::compareTo)
                )
                .toList();

        List<String> expected = List.of("API", "GIT", "JAVA", "MAVEN");
        assertEquals(expected, result);
        assertEquals(copy, source);
    }
}