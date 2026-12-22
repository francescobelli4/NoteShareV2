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

public class FxReportedNotesExplorerTopBarController implements GraphicController {

    private final ModerationController moderationController;
    private final NotificationController notificationController;

    private String currentQuery = "";
    private final String errorTitle = Locales.get("error");

    public FxReportedNotesExplorerTopBarController(ModerationController moderationController, NotificationController notificationController) {
        this.moderationController = moderationController;
        this.notificationController = notificationController;
    }

    public void onSearchButtonClicked(String nameQuery) {
        currentQuery = nameQuery;

        moderationController.performQueryReportedListings(nameQuery)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ModerationException moderationException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(moderationException.getModerationError()));
                    }

                    return null;
                });
    }

    public void onDeleteButtonClicked() {

        try {
            moderationController.performDeleteSelectedListing()
                    .thenRun(() -> {
                        onSearchButtonClicked(currentQuery);
                        notificationController.showSuccess(Locales.get("success"), Locales.get("listing_deleted"));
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
    }
}
