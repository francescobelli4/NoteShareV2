package app.views.fx.graphiccontrollers.overlays;

import app.appcontrollers.LibraryController;
import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.entities.LibraryNoteEntity;
import app.entities.StoreListingEntity;
import app.exceptions.LibraryException;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.viewer.FxViewerView;
import javafx.application.Platform;

public class FxReportedListingInfoController implements GraphicController {

    private final FxNavigator navigator;
    private final FxViewFactory factory;
    private final LibraryController libraryController;
    private final NotificationController notificationController;

    public FxReportedListingInfoController(FxNavigator navigator, FxViewFactory factory, LibraryController libraryController, NotificationController notificationController) {
        this.navigator = navigator;
        this.factory = factory;
        this.libraryController = libraryController;
        this.notificationController = notificationController;
    }

    public void onCloseButtonClicked() {
        navigator.closeOverlay();
    }

    public void onViewButtonClicked(String listingId) {

        onCloseButtonClicked();

        libraryController.getFileFromListingId(listingId).thenAccept(file -> Platform.runLater(() -> {
            FxViewerView fxViewerView = factory.createFxViewerView();
            navigator.showOverlay(fxViewerView);
            fxViewerView.setFile(file);
        })).exceptionally(error -> {
            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof LibraryException libraryException) {
                notificationController.showError(Locales.get("error"), Locales.getErrorLabel(libraryException.getLibraryError()));
            }

            return null;
        });
    }
}
