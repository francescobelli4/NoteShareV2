package app.views.fx.pages.home.explorer;

import app.entities.ExplorerItemEntity;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxBoughtNotesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.util.List;


public class FxBoughtNotesExplorerTopBarView extends FxView<FxBoughtNotesExplorerTopBarController> implements ExplorerModelListener {

    @FXML
    private Button reportButton;
    @FXML
    private Button reviewButton;
    @FXML
    private Button addToLibraryButton;

    private final ExplorerModel explorerModel;

    public FxBoughtNotesExplorerTopBarView(FxBoughtNotesExplorerTopBarController controller, ExplorerModel explorerModel) {
        super(controller);

        this.explorerModel = explorerModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/BoughtNotesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));

        reviewButton.setOnAction(_ -> controller.onReviewButtonClicked());
        addToLibraryButton.setOnAction(_ -> controller.onAddToLibraryButtonClicked());
        reportButton.setOnAction(_ -> controller.onReportButtonClicked());
    }

    @Override
    protected void onClose() {
        // No-op
    }

    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        // No-op
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        disableButtons(true);
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        disableButtons(false);
    }

    @Override
    public void onItemDeSelected() {
        disableButtons(true);
    }

    private void disableButtons(boolean shouldDisable) {
        updateUI(() -> {
            reportButton.setDisable(shouldDisable);
            reviewButton.setDisable(shouldDisable);
            addToLibraryButton.setDisable(shouldDisable);
        });
    }
}
