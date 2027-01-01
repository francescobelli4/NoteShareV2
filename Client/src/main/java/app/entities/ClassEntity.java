package app.entities;

public final class ClassEntity extends ExplorerItemEntity {

    private final String id;
    private final String teacherUsername;

    public ClassEntity(String id, String className, String teacherUsername) {
        super(className);
        this.id = id;
        this.teacherUsername = teacherUsername;
    }

    public String getId() {
        return id;
    }

    public String getTeacherUsername() {
        return teacherUsername;
    }
}
