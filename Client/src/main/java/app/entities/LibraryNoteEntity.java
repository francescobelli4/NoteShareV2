package app.entities;

import app.entities.note.NoteMetadata;

public final class LibraryNoteEntity extends ExplorerItemEntity {

    private LibraryFolderEntity parentFolder;
    private final NoteMetadata metadata;

    public LibraryNoteEntity(String name, NoteMetadata metadata) {
        super(name);
        this.metadata = metadata;
    }

    public LibraryFolderEntity getParentFolder() {
        return parentFolder;
    }

    public void setParentFolder(LibraryFolderEntity parentFolder) {
        this.parentFolder = parentFolder;
    }

    public NoteMetadata getMetadata() {
        return metadata;
    }
}
