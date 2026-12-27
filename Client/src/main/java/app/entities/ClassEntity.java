package app.entities;

public final class ClassEntity extends ExplorerItemEntity {

    private final String id;

    public ClassEntity(String id, String className) {
        super(className);
        this.id = id;
    }

    public String getId() {
        return id;
    }
}
