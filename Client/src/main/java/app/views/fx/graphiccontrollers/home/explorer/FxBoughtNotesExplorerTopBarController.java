package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.views.GraphicController;

public class FxBoughtNotesExplorerTopBarController implements GraphicController {

    private final StoreController storeController;
    private final NotificationController notificationController;

    public FxBoughtNotesExplorerTopBarController(StoreController storeController, NotificationController notificationController) {
        this.storeController = storeController;
        this.notificationController = notificationController;
    }
}
