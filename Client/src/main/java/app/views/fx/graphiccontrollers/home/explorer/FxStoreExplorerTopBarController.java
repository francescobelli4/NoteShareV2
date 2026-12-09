package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.beans.QueryListingsBean;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;
import utils.ListingQueryOrder;

public class FxStoreExplorerTopBarController implements GraphicController {

    private final StoreController storeController;
    private final NotificationController notificationController;

    private ListingQueryOrder listingQueryOrder = ListingQueryOrder.BY_AVERAGE_RATING_DOWN;

    public FxStoreExplorerTopBarController(StoreController storeController, NotificationController notificationController) {
        this.storeController = storeController;
        this.notificationController = notificationController;
    }

    public ListingQueryOrder onOrderButtonPressed() {
        listingQueryOrder = listingQueryOrder.next();
        return listingQueryOrder;
    }

    public void onSearchButtonPressed(String nameQuery) {
        QueryListingsBean queryListingsBean = new QueryListingsBean(
                nameQuery,
                false,
                "",
                listingQueryOrder
        );

        storeController.performQueryListings(queryListingsBean).exceptionally(error -> {
            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof StoreException storeException) {
                notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }
}
