package app.views.fx.pages.home.explorer;

import app.entities.ExplorerItemEntity;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxManageClassesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.util.List;


public class FxManageClassesExplorerTopBarView extends FxView<FxManageClassesExplorerTopBarController> implements ExplorerModelListener {

    @FXML
    private Button createClassButton;
    @FXML
    private Button deleteClassButton;

    private final ExplorerModel explorerModel;

    public FxManageClassesExplorerTopBarView(FxManageClassesExplorerTopBarController controller, ExplorerModel explorerModel) {
        super(controller);

        this.explorerModel = explorerModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/ManageClassesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));

        createClassButton.setOnAction(_ -> controller.onCreateClassButtonClicked());
        deleteClassButton.setOnAction(_ -> controller.onDeleteClassButtonClicked());
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        enableDeleteClassButton(false);
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        enableDeleteClassButton(false);
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        enableDeleteClassButton(true);
    }

    @Override
    public void onItemDeSelected() {
        enableDeleteClassButton(false);
    }

    private void enableDeleteClassButton(boolean shouldEnable) {
        updateUI(() -> deleteClassButton.setDisable(!shouldEnable));
    }
}
