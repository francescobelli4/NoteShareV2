package app.models.classmodel;

import app.entities.ClassEntity;
import app.models.Model;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;

public class ClassesModel implements Model {

    private final List<ClassEntity> createdClasses = new ArrayList<>();

    private final ListenerHelper<ClassModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(ClassModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setCreatedClasses(List<ClassEntity> createdClasses) {
        this.createdClasses.clear();
        this.createdClasses.addAll(createdClasses);

        listeners.triggerEvent(ClassModelListener::createdClassesUpdated);
    }

    @Override
    public void reset() {

    }

    public List<ClassEntity> getCreatedClasses() {
        return List.copyOf(createdClasses);
    }
}
