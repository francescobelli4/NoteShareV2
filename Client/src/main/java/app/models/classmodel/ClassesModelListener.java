package app.models.classmodel;

import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;

import java.util.List;

public interface ClassesModelListener {
    void classesUpdated(List<ClassEntity> classes);
    void selectedClassUpdated(ClassEntity selectedClass, List<ClassNoteEntity> selectedClassNotes);
}
