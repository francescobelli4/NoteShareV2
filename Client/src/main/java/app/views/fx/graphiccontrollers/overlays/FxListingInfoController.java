package app.views.fx.graphiccontrollers.overlays;

import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.entities.StoreListingEntity;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;
import app.views.fx.FxNavigator;

public class FxListingInfoController implements GraphicController {

    private final FxNavigator navigator;
    private final StoreController storeController;
    private final NotificationController notificationController;

    public FxListingInfoController(FxNavigator navigator, StoreController storeController, NotificationController notificationController) {
        this.navigator = navigator;
        this.storeController = storeController;
        this.notificationController = notificationController;
    }

    public void onCloseButtonClicked() {
        navigator.closeOverlay();
    }

    public void onBuyButtonClicked(StoreListingEntity storeListingEntity) {

        storeController.performBuyNote(storeListingEntity.getId())
                .thenRun(() -> {
                    navigator.closeOverlay();
                    notificationController.showSuccess(Locales.get("success"), Locales.get("bought_note", storeListingEntity.getName()));
                })
                .exceptionally(error -> {

                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof StoreException storeException) {
                        notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
                    }

                    return null;
                });
    }
}
