package app.views.fx.graphiccontrollers.store;

import app.entities.StoreListingEntity;
import app.views.GraphicController;
import app.views.fx.FxNavigator;

public class FxListingInfoController implements GraphicController {

    private final FxNavigator navigator;

    public FxListingInfoController(FxNavigator navigator) {
        this.navigator = navigator;
    }

    public void onCloseButtonClicked() {
        navigator.closeOverlay();
    }

    public void onBuyButtonClicked(StoreListingEntity storeListingEntity) {
        // Still not done :D
    }
}
