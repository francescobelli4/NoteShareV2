package app.views.fx.pages.home.explorer;

import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxBoughtNotesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class FxBoughtNotesExplorerTopBarView extends FxView<FxBoughtNotesExplorerTopBarController> {

    public FxBoughtNotesExplorerTopBarView(FxBoughtNotesExplorerTopBarController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/BoughtNotesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {

    }

    @Override
    protected void onClose() {
        // Still not done :D
    }
}
