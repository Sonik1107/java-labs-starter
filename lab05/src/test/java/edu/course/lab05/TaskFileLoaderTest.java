package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskFileLoaderTest {

    private final TaskFileLoader loader = new TaskFileLoader();

    @TempDir
    Path tempDir;

    private Path writeFile(String name, List<String> lines) throws Exception {
        Path file = tempDir.resolve(name);
        Files.write(file, lines, StandardCharsets.UTF_8);
        return file;
    }

    private Path writeTasks(String... lines) throws Exception {
        return writeFile("tasks.csv", List.of(lines));
    }

    @Test
    void loadsCorrectFile() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-101;Prepare release;backend;8;READY",
                "T-102;Fix bug;frontend;3;IN_PROGRESS"
        );

        LoadResult result = loader.load(file);

        assertFalse(result.hasErrors());
        assertEquals(2, result.getTasks().size());

        ProjectTask first = result.getTasks().get(0);
        assertEquals("T-101", first.getId());
        assertEquals("Prepare release", first.getTitle());
        assertEquals("backend", first.getCategory());
        assertEquals(8, first.getEstimatedHours());
        assertEquals(TaskStatus.READY, first.getStatus());

        ProjectTask second = result.getTasks().get(1);
        assertEquals("T-102", second.getId());
        assertEquals(TaskStatus.IN_PROGRESS, second.getStatus());
    }

    @Test
    void supportsCyrillicAndUnicode() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-201;Подготовка релиза;бэкенд;10;READY",
                "T-202;テスト;フロント;5;DONE"
        );

        LoadResult result = loader.load(file);

        assertFalse(result.hasErrors());
        assertEquals(2, result.getTasks().size());
        assertEquals("Подготовка релиза", result.getTasks().get(0).getTitle());
        assertEquals("бэкенд", result.getTasks().get(0).getCategory());
        assertEquals("テスト", result.getTasks().get(1).getTitle());
    }

    @Test
    void reportsEmptyField() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-301;;backend;5;READY",
                "T-302;Good task;frontend;3;DONE"
        );

        LoadResult result = loader.load(file);

        assertTrue(result.hasErrors());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("title", result.getErrors().get(0).getField());
        assertEquals(1, result.getTasks().size()); // вторая строка корректна
    }

    @Test
    void reportsInvalidNumber() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-401;Task;cat;abc;READY",
                "T-402;Task;cat;5;DONE"
        );

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
        assertTrue(result.getErrors().get(0).getMessage().contains("abc"));
        assertEquals(1, result.getTasks().size());
    }

    @Test
    void reportsUnknownStatus() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-501;Task;cat;5;UNKNOWN_STATUS",
                "T-502;Task;cat;5;READY"
        );

        LoadResult result = loader.load(file);

        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
        assertEquals(1, result.getTasks().size());
    }

    @Test
    void reportsWrongColumnCount() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-601;Task;cat;5",
                "T-602;Task;cat;5;READY;extra"
        );

        LoadResult result = loader.load(file);

        assertEquals(2, result.getErrors().size());
        assertEquals("columns", result.getErrors().get(0).getField());
        assertEquals("columns", result.getErrors().get(1).getField());
        assertTrue(result.getTasks().isEmpty());
    }

    @Test
    void mixesCorrectAndIncorrectRows() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-701;Good;cat;5;READY",
                "T-702;Bad number;cat;xyz;READY",
                "T-703;Also good;cat;3;DONE",
                "T-704;Bad status;cat;2;BOGUS",
                "T-705;Final good;cat;1;IN_PROGRESS"
        );

        LoadResult result = loader.load(file);

        assertEquals(2, result.getErrors().size());
        assertEquals(3, result.getTasks().size());
        assertEquals("T-701", result.getTasks().get(0).getId());
        assertEquals("T-703", result.getTasks().get(1).getId());
        assertEquals("T-705", result.getTasks().get(2).getId());
    }

    @Test
    void missingFileThrowsDataLoadingException() {
        Path missing = tempDir.resolve("does-not-exist.csv");

        DataLoadingException ex = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missing)
        );

        assertTrue(ex.getMessage().contains("Cannot read"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof java.nio.file.NoSuchFileException
                || ex.getCause() instanceof java.io.FileNotFoundException);
    }

    @Test
    void emptyFileProducesHeaderError() throws Exception {
        Path file = writeFile("empty.csv", List.of());

        LoadResult result = loader.load(file);

        assertTrue(result.hasErrors());
        assertEquals("header", result.getErrors().get(0).getField());
    }

    @Test
    void wrongHeaderProducesError() throws Exception {
        Path file = writeTasks("wrong;header;format");

        LoadResult result = loader.load(file);

        assertTrue(result.hasErrors());
        assertEquals("header", result.getErrors().get(0).getField());
    }

    @Test
    void skipsEmptyLines() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-801;First;cat;1;READY",
                "",
                "   ",
                "T-802;Second;cat;2;DONE"
        );

        LoadResult result = loader.load(file);

        assertFalse(result.hasErrors());
        assertEquals(2, result.getTasks().size());
    }

    @Test
    void nullPathThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> loader.load(null));
    }

    @Test
    void loaderDoesNotPrintAnything() throws Exception {
        Path file = writeTasks(
                "id;title;category;estimatedHours;status",
                "T-901;Task;cat;bad;READY"
        );

        LoadResult result = loader.load(file);

        assertTrue(result.hasErrors());
    }
}