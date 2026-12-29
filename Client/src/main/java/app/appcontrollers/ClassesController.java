package app.appcontrollers;

import app.entities.ClassEntity;
import app.entities.ExplorerItemEntity;
import app.exceptions.ClassException;
import app.models.classmodel.ClassesModel;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.network.ConnectionManager;
import dtos.*;
import errors.ClassError;
import errors.DeleteClassError;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class ClassesController {

    private final ExplorerModel explorerModel;
    private final ClassesModel classesModel;

    public ClassesController (ExplorerModel explorerModel, ClassesModel classesModel) {
        this.explorerModel = explorerModel;
        this.classesModel = classesModel;
    }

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

    public CompletableFuture<Void> performGetClassData(String classId) {

        GetClassDataRequestDTO request = new GetClassDataRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                   switch (response) {
                       case GetClassDataResponseDTO getClassDataResponseDTO -> {}
                       case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                       default -> throw new IllegalStateException("Unexpected Response");
                   }
                });
    }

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
                                        createdClassDTO.name()
                                ));
                            }

                            classesModel.setCreatedClasses(createdClasses);

                            if (inManageClassesMode()) explorerModel.setItems(createdClasses);
                        }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    public CompletableFuture<Void> performDeleteSelectedClass() throws ClassException {

        ExplorerItemEntity selectedItem = explorerModel.getSelectedItem();

        if (!(selectedItem instanceof ClassEntity classEntity)) throw new ClassException(DeleteClassError.ITEM_IS_NOT_CLASSENTITY);

        return performDeleteClass(classEntity.getId());
    }

    public CompletableFuture<Void> performDeleteClass(String classId) {
        DeleteClassRequestDTO request = new DeleteClassRequestDTO(
                ConnectionManager.nextRequestId(),
                classId
        );

        return ConnectionManager.sendAsync(request).orTimeout(10, TimeUnit.SECONDS)
                .thenAccept(response -> {
                    switch (response) {
                        case DeleteClassResponseDTO _ -> {/* No-op */ }
                        case ErrorResponseDTO error -> throw new ClassException((ClassError) error.error());
                        default -> throw new IllegalStateException("Unexpected Response");
                    }
                });
    }

    private boolean inManageClassesMode() {
        return explorerModel.getMode() == ExplorerMode.MANAGE_CLASSES;
    }
}
