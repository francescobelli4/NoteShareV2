package app.views.fx.pages.home.explorer;

import app.entities.ExplorerItemEntity;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxReportedNotesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.util.List;


public class FxReportedNotesExplorerTopBarView extends FxView<FxReportedNotesExplorerTopBarController> implements ExplorerModelListener {

    @FXML
    private Button searchButton;
    @FXML
    private Button deleteButton;
    @FXML
    private TextField searchTextField;

    private final ExplorerModel explorerModel;

    public FxReportedNotesExplorerTopBarView(FxReportedNotesExplorerTopBarController controller, ExplorerModel explorerModel) {
        super(controller);

        this.explorerModel = explorerModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/ReportedNotesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));

        searchButton.setOnAction(_ -> controller.onSearchButtonClicked(searchTextField.getText()));
        deleteButton.setOnAction(_ -> controller.onDeleteButtonClicked());
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        enableDeleteButton(false);
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        enableDeleteButton(false);
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        enableDeleteButton(true);
    }

    @Override
    public void onItemDeSelected() {
        enableDeleteButton(false);
    }

    private void enableDeleteButton(boolean shouldEnable) {
        updateUI(() -> deleteButton.setDisable(!shouldEnable));
    }
}
