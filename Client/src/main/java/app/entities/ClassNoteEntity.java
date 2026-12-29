package app.entities;

public final class ClassNoteEntity extends ExplorerItemEntity {

    private final String id;
    private final String classId;

    public ClassNoteEntity(String name, String id, String classId) {
        super(name);

        this.id = id;
        this.classId = classId;
    }

    public String getId() {
        return id;
    }

    public String getClassId() {
        return classId;
    }
}
