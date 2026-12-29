package app.daos.files;

public interface FilesDAO {
    boolean saveFile(String fileId, byte[] file);
    byte[] load(String fileId);
    boolean delete(String fileId);
}
