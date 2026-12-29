package app.daos.classnotes;

import app.entities.ClassNoteEntity;

import java.util.List;

public interface ClassNotesDAO {
    boolean add(ClassNoteEntity classNoteEntity);
    ClassNoteEntity getNote(String classId, String noteId);
    List<ClassNoteEntity> getClassNotes(String classId);
    boolean delete(ClassNoteEntity classNoteEntity);
    boolean deleteForClass(String classId);
}
