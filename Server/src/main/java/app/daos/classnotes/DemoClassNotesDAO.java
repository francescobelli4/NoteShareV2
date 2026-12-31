package app.daos.classnotes;

import app.entities.ClassNoteEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DemoClassNotesDAO implements ClassNotesDAO {

    private final Map<String, List<ClassNoteEntity>> classNotes = new ConcurrentHashMap<>();

    @Override
    public boolean add(ClassNoteEntity classNoteEntity) {
        classNotes.computeIfAbsent(classNoteEntity.classId(), _ -> new ArrayList<>());

        List<ClassNoteEntity> thisClassNotes = classNotes.get(classNoteEntity.classId());

        for (ClassNoteEntity classNote : thisClassNotes) {
            if (Objects.equals(classNote.id(), classNoteEntity.id())) return false;
        }

        return thisClassNotes.add(classNoteEntity);
    }

    @Override
    public ClassNoteEntity getNote(String classId, String noteId) {

        List<ClassNoteEntity> thisClassNotes = classNotes.get(classId);

        if (thisClassNotes == null || thisClassNotes.isEmpty()) return null;

        for (ClassNoteEntity classNote : thisClassNotes) {
            if (Objects.equals(classNote.id(), noteId)) return classNote;
        }

        return null;
    }

    @Override
    public List<ClassNoteEntity> getClassNotes(String classId) {
        List<ClassNoteEntity> thisClassNotes = classNotes.get(classId);
        return thisClassNotes != null ? List.copyOf(thisClassNotes) : new ArrayList<>();
    }

    @Override
    public boolean delete(ClassNoteEntity classNoteEntity) {

        List<ClassNoteEntity> thisClassNotes = classNotes.get(classNoteEntity.classId());

        if (thisClassNotes == null || thisClassNotes.isEmpty()) return false;

        return thisClassNotes.removeIf(classNote -> Objects.equals(classNote.id(), classNoteEntity.id()));
    }

    @Override
    public boolean deleteForClass(String classId) {
        classNotes.remove(classId);
        return true;
    }
}
