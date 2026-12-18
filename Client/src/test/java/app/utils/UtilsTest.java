package app.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UtilsTest {

    @TempDir
    Path tempDir;

    @Test
    void findFile() throws IOException {
        Path tempFile = tempDir.resolve("a.txt");
        Utils.createFile(tempFile, "test");
        Optional<Path> foundFile = Utils.findFile(tempFile);
        assertTrue(foundFile.isPresent());
        assertEquals(tempFile, foundFile.get());
    }

    @Test
    void findFile_NotExists() {
        assertTrue(Utils.findFile(tempDir.resolve("abc.txt")).isEmpty());
    }

    @Test
    void readFile() throws IOException {
        Path tempFile = tempDir.resolve("a.txt");
        Utils.createFile(tempFile, "test");
        assertEquals("test", Utils.readFile(tempFile));
    }

    @Test
    void findFolder() {
        assertTrue(Utils.findFolder(tempDir).isPresent());
        assertEquals(tempDir, Utils.findFolder(tempDir).get());
    }

    @Test
    void findFolder_NotExists() {
        assertTrue(Utils.findFolder(tempDir.resolve("abc.txt")).isEmpty());
    }

    @Test
    void createDir() throws IOException {
        Path folder = tempDir.resolve("nested");

        Utils.createDir(folder);
        assertTrue(Utils.findFolder(folder).isPresent());
    }

    @Test
    void createDir_AlreadyExists() {
        assertDoesNotThrow(() -> Utils.createDir(tempDir));
        assertTrue(Files.isDirectory(tempDir));
    }

    @Test
    void inIntervalTest() {
        assertTrue(Utils.inInterval(5, 0, 10));
        assertFalse(Utils.inInterval(5, 6, 10));
    }
}