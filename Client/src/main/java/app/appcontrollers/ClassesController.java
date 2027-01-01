package app.appcontrollers;

import app.beans.AddNoteBean;
import app.beans.DeleteNoteBean;
import app.beans.GetClassNoteFileBean;
import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.entities.ExplorerItemEntity;
import app.exceptions.ClassException;
import app.models.classmodel.ClassesModel;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.network.ConnectionManager;
import app.utils.Utils;
import dtos.*;
import errors.AddClassNoteError;
import errors.ClassError;
import errors.ClassesServiceError;
import errors.DeleteClassError;
import utils.ClassRules;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ClassesController {

    private final ExplorerModel explorerModel;
    private final ClassesModel classesModel;

    public ClassesController (ExplorerModel explorerModel, ClassesModel classesModel) {
        this.explorerModel = explorerModel;
        this.classesModel = classesModel;
    }

    /**
     * This function should retrieve a class note's PDF file from server.
     * @param getClassNoteFileBean a bean containing class id and note id
     * @return a CompletableFuture<File> used by the view to start the PDF viewer
     */
    public CompletableFuture<File> performGetClassNoteFile(GetClassNoteFileBean getClassNoteFileBean) {

        GetClassNoteFileRequestDTO request = new GetClassNoteFileRequestDTO(
                ConnectionManager.nextRequestId(),
                getClassNoteFileBean.classId(),
                getClassNoteFileBean.noteId()
        );

        return ConnectionManager.sendAsync(request).orTimeout(60, TimeUnit.SECONDS)
                .thenApply(response -> {
                    switch (response) {
                        case GetClassNoteFileResponseDTO getClassNoteFileResponseDTO -> {
                            try {
                                Path path = Utils.getTempDir().resolve(getClassNoteFileBean.noteId() + ".pdf");
                                Utils.createFile(path, getClassNoteFileResponseDTO.file());
                                return path.toFile();
                            } catch (IOException _) {
                                throw new ClassException(ClassesServiceError.COULD_NOT_SAVE_NOTE_FILE);
                            }
                        }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should delete a class note from the server.
     * @return a CompletableFuture<Void> used by the view to show possible errors
     * @throws ClassException in case selected item is not a ClassEntity
     */
    public CompletableFuture<Void> performDeleteSelectedClassNote() throws ClassException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof ClassNoteEntity classNoteEntity)) throw new ClassException(ClassesServiceError.ITEM_IS_NOT_A_CLASS_NOTE);

        ClassEntity selectedClass = classesModel.getSelectedClass();
        if (selectedClass == null) throw new ClassException(AddClassNoteError.NO_CLASS_SELECTED);

        DeleteNoteBean deleteNoteBean = new DeleteNoteBean(
                selectedClass.getId(),
                classNoteEntity.getId()
        );

        return performDeleteClassNote(deleteNoteBean);
    }

    /**
     * This function should delete a class note from the server basing on its class id and note id.
     * @param deleteNoteBean a bean containing class id and note id
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performDeleteClassNote(DeleteNoteBean deleteNoteBean) {

        DeleteClassNoteRequestDTO request = new DeleteClassNoteRequestDTO(
                ConnectionManager.nextRequestId(),
                deleteNoteBean.classId(),
                deleteNoteBean.noteId()
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case DeleteClassNoteResponseDTO _ -> performGetClassData(deleteNoteBean.classId());
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should upload a new class note PDF to the server.
     * @param addNoteBean a bean containing the local PDF file's path and the note's name
     * @return a CompletableFuture<Void> used by the view to show possible errors
     * @throws ClassException in case a class is not selected, or it was impossible to read the file at path.
     */
    public CompletableFuture<Void> performAddClassNote(AddNoteBean addNoteBean) throws ClassException {

        ClassEntity selectedClass = classesModel.getSelectedClass();
        if (selectedClass == null) throw new ClassException(AddClassNoteError.NO_CLASS_SELECTED);

        byte[] fileBytes;
        try {
            fileBytes = Files.readAllBytes(Path.of(addNoteBean.path()));
        } catch (IOException _) {
            throw new ClassException(AddClassNoteError.COULD_NOT_READ_FILE);
        }

        Optional<AddClassNoteError> fileError = ClassRules.isFileValid(fileBytes);
        if (fileError.isPresent()) throw new ClassException(fileError.get());

        AddClassNoteRequestDTO request = new AddClassNoteRequestDTO(
                ConnectionManager.nextRequestId(),
                selectedClass.getId(),
                addNoteBean.name(),
                fileBytes
        );

        return ConnectionManager.sendAsync(request).orTimeout(60, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case AddClassNoteResponseDTO _ -> performGetClassData(selectedClass.getId());
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This class should create a new class on the server
     * @param name the class name
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performCreateClass(String name) {

        CreateClassRequestDTO request = new CreateClassRequestDTO(
                ConnectionManager.nextRequestId(),
                name
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case CreateClassResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should retrieve a class' data basing on the class id
     * @param classId the class id
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performGetClassData(String classId) {

        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                   switch (response) {
                       case GetClassDataResponseDTO getClassDataResponseDTO -> {

                           ClassDTO selectedClassDTO = getClassDataResponseDTO.selectedClass();
                           ClassEntity selectedClass = new ClassEntity(
                                   selectedClassDTO.id(),
                                   selectedClassDTO.name(),
                                   selectedClassDTO.teacherUsername()
                           );

                           List<ClassNoteDTO> selectedClassNotesDTOs = getClassDataResponseDTO.classNotes();
                           List<ClassNoteEntity> selectedClassNotes = new ArrayList<>();
                           for (ClassNoteDTO classNoteDTO : selectedClassNotesDTOs) {
                               selectedClassNotes.add(new ClassNoteEntity(
                                       classNoteDTO.name(),
                                       classNoteDTO.id(),
                                       classNoteDTO.classId()
                               ));
                           }

                           classesModel.setSelectedClass(selectedClass, selectedClassNotes);

                           if (inManageClassesMode() || inMyClassesMode()) explorerModel.setItems(selectedClassNotes);
                       }
                       case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                       default -> throw new IllegalStateException("Unexpected Response");
                   }
                });
    }

    /**
     * This function should retrieve a list of this user's created classes
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performGetCreatedClasses() {
        GetCreatedClassesRequestDTO request = new GetCreatedClassesRequestDTO(
                ConnectionManager.nextRequestId()
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case GetCreatedClassesResponseDTO getCreatedClassesResponseDTO -> {

                            List<ClassEntity> createdClasses = new ArrayList<>();
                            for (ClassDTO createdClassDTO : getCreatedClassesResponseDTO.createdClasses()) {
                                createdClasses.add(new ClassEntity(
                                        createdClassDTO.id(),
                                        createdClassDTO.name(),
                                        createdClassDTO.teacherUsername()
                                ));
                            }

                            classesModel.setClasses(createdClasses);

                            if (inManageClassesMode()) explorerModel.setItems(createdClasses);
                        }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should delete the selected class from the server.
     * @return a CompletableFuture<Void> used by the view to show possible errors
     * @throws ClassException in case the selected item is not a class
     */
    public CompletableFuture<Void> performDeleteSelectedClass() throws ClassException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof ClassEntity classEntity)) throw new ClassException(DeleteClassError.ITEM_IS_NOT_CLASSENTITY);

        return performDeleteClass(classEntity.getId());
    }

    /**
     * This function should delete a class from the server basing on its class id
     * @param classId the class id
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performDeleteClass(String classId) {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case DeleteClassResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should add a participation to a class for this user.
     * @param classId the class' id
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performJoinClass(String classId) {
        JoinClassRequestDTO request = new JoinClassRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case JoinClassResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should remove this user's participation from the selected class
     * @return a CompletableFuture<Void> used by the view to show possible errors
     * @throws ClassException in case selected item is not a class
     */
    public CompletableFuture<Void> performQuitSelectedClass() throws ClassException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof ClassEntity classEntity)) throw new ClassException(ClassesServiceError.ITEM_IS_NOT_A_CLASS_ENTITY);

        return performQuitClass(classEntity.getId());
    }

    /**
     * This function should remove this user's participation from the class specified by classId
     * @param classId the class' id
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performQuitClass(String classId) {
        QuitClassRequestDTO request = new QuitClassRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case QuitClassResponseDTO _ -> { /* No-op */ }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should retrieve a list of this user's joined classes from the server
     * @return a CompletableFuture<Void> used by the view to show possible errors
     */
    public CompletableFuture<Void> performGetJoinedClasses() {
        GetJoinedClassesRequestDTO request = new GetJoinedClassesRequestDTO(
                ConnectionManager.nextRequestId()
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case GetJoinedClassesResponseDTO getJoinedClassesResponseDTO -> {

                            List<ClassEntity> joinedClasses = new ArrayList<>();
                            for (ClassDTO createdClassDTO : getJoinedClassesResponseDTO.joinedClasses()) {
                                joinedClasses.add(new ClassEntity(
                                        createdClassDTO.id(),
                                        createdClassDTO.name(),
                                        createdClassDTO.teacherUsername()
                                ));
                            }

                            classesModel.setClasses(joinedClasses);

                            if (inMyClassesMode()) explorerModel.setItems(joinedClasses);
                        }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    /**
     * This function should reset the classes model to clear the selected class
     */
    public void resetSelectedClass() {
        classesModel.reset();
    }

    public String getSelectedClassId() {
        ClassEntity selectedClass = classesModel.getSelectedClass();
        return selectedClass != null ? selectedClass.getId() : null;
    }

    private boolean inManageClassesMode() {
        return explorerModel.getMode() == ExplorerMode.MANAGE_CLASSES;
    }

    private boolean inMyClassesMode() {
        return explorerModel.getMode() == ExplorerMode.MY_CLASSES;
    }
}
