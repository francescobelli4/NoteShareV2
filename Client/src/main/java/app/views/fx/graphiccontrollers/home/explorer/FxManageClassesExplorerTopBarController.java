package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.ClassesController;
import app.appcontrollers.NotificationController;
import app.beans.AddNoteBean;
import app.exceptions.ClassException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.AddClassNoteError;
import errors.CreateClassError;
import utils.ClassRules;

import java.util.Optional;

public class FxManageClassesExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final FxNavigator navigator;
    private final ClassesController classesController;
    private final NotificationController notificationController;

    private final String errorTitle = Locales.get("error");
    private final String successTitle = Locales.get("success");

    public FxManageClassesExplorerTopBarController(FxViewFactory factory, FxNavigator navigator, ClassesController classesController, NotificationController notificationController) {
        this.factory = factory;
        this.navigator = navigator;
        this.classesController = classesController;
        this.notificationController = notificationController;
    }

    public void onCreateClassButtonClicked() {
        FxDialogView createClassDialog = factory.createFxDialogView();

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addTextField("class_name", Locales.get("dialog.class_name"));

        createClassDialog.populate(Locales.get("create_class"), dialogSpecs, output -> {
            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(CreateClassError.NAME_NULL));
                return;
            }

            String name = output.get("class_name");
            if (name == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(CreateClassError.NAME_NULL));
                return;
            }

            Optional<CreateClassError> err = ClassRules.isClassNameValid(name);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            classesController.performCreateClass(name)
                    .thenRun(() -> {
                        notificationController.showSuccess(successTitle, Locales.get("class_created", name));
                        classesController.performGetCreatedClasses();
                    })
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof ClassException classException) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                        }

                        return null;
                    });
        });

        navigator.showOverlay(createClassDialog);
    }

    public void onDeleteClassButtonClicked() {
        try {
            classesController.performDeleteSelectedClass()
                    .thenRun(() -> {
                        notificationController.showSuccess(successTitle, Locales.get("class_deleted"));
                        classesController.performGetCreatedClasses();
                    });
        } catch (ClassException e) {
            notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
        }
    }

    public void onBackButtonClicked() {
        classesController.resetSelectedClass();

        classesController.performGetCreatedClasses()
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException classException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                    }

                    return null;
                });
    }

    public String getSelectedClassId() {

        String classId = classesController.getSelectedClassId();

        if (classId != null) notificationController.showSuccess(successTitle, Locales.get("class_id_copied"));

        return classId;
    }

    public void onAddNoteButtonClicked() {

        FxDialogView addNoteDialog = factory.createFxDialogView();

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addTextField("note_name", Locales.get("dialog.note_name"));
        dialogSpecs.addFileChooser("chosen_file");

        addNoteDialog.populate(Locales.get("dialog.add_note"), dialogSpecs, output -> {
            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(AddClassNoteError.NAME_NULL));
                return;
            }

            String name = output.get("note_name");
            if (name == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(AddClassNoteError.NAME_NULL));
                return;
            }

            Optional<AddClassNoteError> err = ClassRules.isNoteNameValid(name);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            String chosenFile = output.get("chosen_file");
            if (chosenFile == null) {
                notificationController.showError(errorTitle, Locales.get("dialog.file_not_chosen"));
                return;
            }

            AddNoteBean addNoteBean = new AddNoteBean(
                    name,
                    chosenFile
            );

            try {
                classesController.performAddClassNote(addNoteBean)
                        .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("class_note_added")))
                        .exceptionally(error -> {
                            Throwable cause = error.getCause() != null ? error.getCause() : error;

                            if (cause instanceof ClassException classException) {
                                notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                            }

                            return null;
                        });
            } catch (ClassException e) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
            }
        });

        navigator.showOverlay(addNoteDialog);
    }

    public void onDeleteNoteButtonClicked() {
        try {
            classesController.performDeleteSelectedClassNote()
                    .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("class_note_deleted")))
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof ClassException classException) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                        }

                        return null;
                    });
        } catch (ClassException e) {
            notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
        }
    }
}
