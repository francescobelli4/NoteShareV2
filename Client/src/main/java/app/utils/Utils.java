package app.utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Optional;

public class Utils {

    private Utils() { }

    /**
     * This function returns a path to the app's local folder
     * @return the path to the app's local folder
     */
    public static Path getAppDir() {

        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            return Path.of(System.getenv("APPDATA"), "NoteShare");
        }

        return Path.of(System.getProperty("user.home"), ".local", "share", "NoteShare");
    }

    public static Path getTempDir() {
        return Path.of(getAppDir().toString(), "temp");
    }

    public static Path getUserDir(String username) {
        return Path.of(getAppDir().toString(), username);
    }

    public static Path getUserPurchasedNoteDir(String username) {
        return Path.of(getUserDir(username).toString(), "purchased");
    }

    public static Optional<Path> findFile(Path path) {
        return Files.isRegularFile(path) ? Optional.of(path) : Optional.empty();
    }

    public static Optional<Path> findFolder(Path path) {
        return Files.isDirectory(path) ? Optional.of(path) : Optional.empty();
    }

    public static String readFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public static void createFile(Path path, String content) throws IOException {
        createFile(path, content.getBytes(StandardCharsets.UTF_8));
    }

    public static void createFile(Path path, byte[] content) throws IOException {
        Files.createDirectories(path.getParent());

        try {
            Files.createFile(path);
        } catch (IOException _) { /* File already exists, ok anyway */ }

        try {
            Files.write(path, content);
        } catch (IOException e) {
            Files.deleteIfExists(path);
            throw e;
        }
    }

    public static void deleteFile(Path path) throws IOException {
        Files.deleteIfExists(path);
    }

    public static void createDir(Path path) throws IOException {
        Files.createDirectories(path);
    }

    public static void deleteDir(Path path) throws IOException {
        Optional<Path> opt = findFolder(path);
        if (opt.isEmpty()) return;

        Path folder = opt.get();

        // Using walkFileTree from Files.delete(Path path) description to clear entries in folder
        Files.walkFileTree(folder, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            // Deleting subfolders...
            @Override
            public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                Files.delete(dir);
                return FileVisitResult.CONTINUE;
            }
        });
    }

    public static boolean inInterval(double n, double min, double max) {
        return (n > min && n < max);
    }
}
