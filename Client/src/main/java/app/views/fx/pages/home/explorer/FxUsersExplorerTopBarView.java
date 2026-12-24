package app.views.fx.pages.home.explorer;

import app.entities.ExplorerItemEntity;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxUsersExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.util.List;


public class FxUsersExplorerTopBarView extends FxView<FxUsersExplorerTopBarController> implements ExplorerModelListener {

    @FXML
    private Button searchButton;
    @FXML
    private Button changeRoleButton;
    @FXML
    private TextField searchTextField;

    private final ExplorerModel explorerModel;

    public FxUsersExplorerTopBarView(FxUsersExplorerTopBarController controller, ExplorerModel explorerModel) {
        super(controller);

        this.explorerModel = explorerModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/UsersExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));

        searchButton.setOnAction(_ -> controller.onSearchButtonClicked(searchTextField.getText()));
        changeRoleButton.setOnAction(_ -> controller.onChangeRoleButtonClicked());
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        enableChangeRoleButton(false);
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        enableChangeRoleButton(false);
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        enableChangeRoleButton(true);
    }

    @Override
    public void onItemDeSelected() {
        enableChangeRoleButton(false);
    }

    private void enableChangeRoleButton(boolean shouldEnable) {
        updateUI(() -> {
            changeRoleButton.setDisable(!shouldEnable);
        });
    }
}
