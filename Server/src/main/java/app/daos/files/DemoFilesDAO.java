package app.daos.files;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * This DAO should manage the persistency of PDF files associated with the listings and classes.
 */
public class DemoFilesDAO implements FilesDAO {

    private final Map<String, byte[]> files = new ConcurrentHashMap<>();

    @Override
    public boolean saveFile(String fileId, byte[] file) {
        return files.putIfAbsent(fileId, file) == null;
    }

    @Override
    public byte[] load(String fileId) {
        return files.get(fileId);
    }

    @Override
    public boolean delete(String fileId) {
        return files.remove(fileId) != null;
    }
}
