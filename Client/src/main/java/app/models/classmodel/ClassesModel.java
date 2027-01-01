package app.models.classmodel;

import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.models.Model;
import app.utils.ListenerHelper;
import app.utils.Subscription;

import java.util.ArrayList;
import java.util.List;

public class ClassesModel implements Model {

    private final List<ClassEntity> classes = new ArrayList<>();
    private ClassEntity selectedClass;
    private final List<ClassNoteEntity> selectedClassNotes = new ArrayList<>();

    private final ListenerHelper<ClassesModelListener> listeners = new ListenerHelper<>();

    public Subscription addListener(ClassesModelListener listener) {
        return listeners.subscribe(listener);
    }

    public void setClasses(List<ClassEntity> classes) {
        this.classes.clear();
        this.classes.addAll(classes);

        listeners.triggerEvent(listener -> listener.classesUpdated(classes));
    }

    public void setSelectedClass(ClassEntity selectedClass, List<ClassNoteEntity> selectedClassNotes) {
        this.selectedClass = selectedClass;

        this.selectedClassNotes.clear();
        this.selectedClassNotes.addAll(selectedClassNotes);

        listeners.triggerEvent(listener -> listener.selectedClassUpdated(selectedClass, selectedClassNotes));
    }

    @Override
    public void reset() {
        setClasses(new ArrayList<>());
        setSelectedClass(null, new ArrayList<>());
    }

    public List<ClassEntity> getClasses() {
        return List.copyOf(classes);
    }

    public ClassEntity getSelectedClass() {
        return selectedClass;
    }

    public List<ClassNoteEntity> getSelectedClassNotes() {
        return selectedClassNotes;
    }
}
