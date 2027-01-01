package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.ClassesController;
import app.appcontrollers.NotificationController;
import app.exceptions.ClassException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.JoinClassError;
import utils.ClassRules;

import java.util.Optional;

public class FxMyClassesExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final FxNavigator navigator;
    private final ClassesController classesController;
    private final NotificationController notificationController;

    private final String errorTitle = Locales.get("error");
    private final String successTitle = Locales.get("success");

    public FxMyClassesExplorerTopBarController(FxViewFactory factory, FxNavigator navigator, ClassesController classesController, NotificationController notificationController) {
        this.factory = factory;
        this.navigator = navigator;
        this.classesController = classesController;
        this.notificationController = notificationController;
    }

    public void onJoinClassButtonClicked() {
        FxDialogView joinClassDialog = factory.createFxDialogView();

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addTextField("class_id", Locales.get("dialog.class_id"));

        joinClassDialog.populate(Locales.get("join_class"), dialogSpecs, output -> {
            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(JoinClassError.ID_NULL));
                return;
            }

            String id = output.get("class_id");
            Optional<JoinClassError> err = ClassRules.isClassIdValid(id);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            classesController.performJoinClass(id)
                    .thenRun(() -> {
                        notificationController.showSuccess(successTitle, Locales.get("class_joined"));
                        classesController.performGetJoinedClasses();
                    })
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof ClassException classException) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                        }

                        return null;
                    });
        });

        navigator.showOverlay(joinClassDialog);
    }

    public void onQuitClassButtonClicked() {

        try {
            classesController.performQuitSelectedClass()
                    .thenRun(() -> {
                        notificationController.showSuccess(successTitle, Locales.get("class_quit"));
                        classesController.performGetJoinedClasses();
                    })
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

    public void onBackButtonClicked() {
        classesController.resetSelectedClass();

        classesController.performGetJoinedClasses()
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException classException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                    }

                    return null;
                });
    }
}
