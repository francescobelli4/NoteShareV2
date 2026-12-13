package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;

import java.util.ArrayList;
import java.util.List;

public class FxBoughtNotesExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final StoreController storeController;
    private final NotificationController notificationController;

    public FxBoughtNotesExplorerTopBarController(FxViewFactory factory, StoreController storeController, NotificationController notificationController) {
        this.factory = factory;
        this.storeController = storeController;
        this.notificationController = notificationController;
    }

    public void onReviewButtonClicked() {

    }

    public void onAddToLibraryButtonClicked() {

        FxDialogView reviewDialog = factory.createFxDialogView();

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addComboBox("rating", new ArrayList<>(List.of("0", "1", "2", "3", "4", "5")));

        reviewDialog.populate(Locales.get("review"), dialogSpecs, output -> {


        });
    }
}
