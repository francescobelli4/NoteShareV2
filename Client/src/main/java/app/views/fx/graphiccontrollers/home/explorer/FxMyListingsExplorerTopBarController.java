package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;

public class FxMyListingsExplorerTopBarController implements GraphicController {

    private final StoreController storeController;
    private final NotificationController notificationController;

    public FxMyListingsExplorerTopBarController(StoreController storeController, NotificationController notificationController) {
        this.storeController = storeController;
        this.notificationController = notificationController;
    }

    public void onDeleteButtonPressed() {

        try {
            storeController.performDeleteSelectedListing().exceptionally(error -> {
                Throwable cause = error.getCause() != null ? error.getCause() : error;

                if (cause instanceof StoreException storeException) {
                    notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
                }

                return null;
            });
        } catch (StoreException e) {
            notificationController.showError(Locales.get("error"), Locales.getErrorLabel(e.getStoreError()));
        }
    }
}
