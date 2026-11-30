package app.views.fx.pages.home.explorer;

import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxStoreExplorerTopBarController;



public class FxStoreExplorerTopBarView extends FxView<FxStoreExplorerTopBarController> {

    public FxStoreExplorerTopBarView(FxStoreExplorerTopBarController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/StoreExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        // No-op
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }
}
