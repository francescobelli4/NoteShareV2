package app.views.fx.pages.home.explorer;

import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxMyListingsExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;


public class FxMyListingsExplorerTopBarView extends FxView<FxMyListingsExplorerTopBarController> {

    @FXML
    private Button deleteButton;

    public FxMyListingsExplorerTopBarView(FxMyListingsExplorerTopBarController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/MyListingsExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        deleteButton.setOnAction(_ -> controller.onDeleteButtonPressed());
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }
}
