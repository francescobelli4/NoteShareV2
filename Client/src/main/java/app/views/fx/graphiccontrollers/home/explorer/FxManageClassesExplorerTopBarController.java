package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.ClassesController;
import app.appcontrollers.NotificationController;
import app.exceptions.ClassException;
import app.exceptions.ModerationException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.CreateClassError;
import utils.ClassRules;

import java.util.Optional;

public class FxManageClassesExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final FxNavigator navigator;
    private final ClassesController classesController;
    private final NotificationController notificationController;

    private final String errorTitle = Locales.get("error");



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

            Optional<CreateClassError> err = ClassRules.isNameValid(name);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            classesController.performCreateClass(name)
                    .thenRun(() -> {
                        notificationController.showSuccess(Locales.get("success"), Locales.get("class_created", name));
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
                        notificationController.showSuccess(Locales.get("success"), Locales.get("class_deleted"));
                        classesController.performGetCreatedClasses();
                    });
        } catch (ClassException e) {
            notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
        }
    }
}
