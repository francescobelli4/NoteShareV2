package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.ModerationController;
import app.appcontrollers.NotificationController;
import app.exceptions.ModerationException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.ModerationServiceError;
import permissions.Role;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class FxUsersExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final FxNavigator navigator;
    private final ModerationController moderationController;
    private final NotificationController notificationController;

    private String currentQuery = "";
    private final String errorTitle = Locales.get("error");

    public FxUsersExplorerTopBarController(FxViewFactory factory, FxNavigator navigator, ModerationController moderationController, NotificationController notificationController) {
        this.factory = factory;
        this.navigator = navigator;
        this.moderationController = moderationController;
        this.notificationController = notificationController;
    }

    public void onSearchButtonClicked(String nameQuery) {

        currentQuery = nameQuery;

        moderationController.performQueryUsers(nameQuery)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ModerationException moderationException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(moderationException.getModerationError()));
                    }

                    return null;
                });
    }

    public void onChangeRoleButtonClicked() {

        FxDialogView roleDialog = factory.createFxDialogView();

        Map<String, Role> labelToRole = new HashMap<>();
        for (Role role : Role.values()) {
            labelToRole.put(Locales.get(role.toString().toLowerCase(Locale.ROOT)), role);
        }

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addComboBox("role", new ArrayList<>(labelToRole.keySet()));

        roleDialog.populate(Locales.get("choose_target_role"), dialogSpecs, output -> {
            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ModerationServiceError.ROLE_NOT_VALID));
                return;
            }

            String role = output.get("role");
            if (role == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ModerationServiceError.ROLE_NOT_VALID));
                return;
            }

            Role selectedRole = labelToRole.get(role);
            if (selectedRole == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ModerationServiceError.ROLE_NOT_VALID));
                return;
            }

            try {
                moderationController.performChangeSelectedUserRole(selectedRole)
                        .thenRun(() -> {
                            notificationController.showSuccess(Locales.get("success"), Locales.get("role_changed"));
                            onSearchButtonClicked(currentQuery);
                        })
                        .exceptionally(error -> {

                            Throwable cause = error.getCause() != null ? error.getCause() : error;

                            if (cause instanceof ModerationException moderationException) {
                                notificationController.showError(errorTitle, Locales.getErrorLabel(moderationException.getModerationError()));
                            }

                            return null;
                        });
            } catch (ModerationException e) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(e.getModerationError()));
            }
        });

        navigator.showOverlay(roleDialog);
    }
}
