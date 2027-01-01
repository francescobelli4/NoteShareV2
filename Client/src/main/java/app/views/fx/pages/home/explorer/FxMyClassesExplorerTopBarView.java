package app.views.fx.pages.home.explorer;

import app.entities.ClassEntity;
import app.entities.ClassNoteEntity;
import app.entities.ExplorerItemEntity;
import app.models.classmodel.ClassesModel;
import app.models.classmodel.ClassesModelListener;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxMyClassesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;

import java.util.List;


public class FxMyClassesExplorerTopBarView extends FxView<FxMyClassesExplorerTopBarController> implements ExplorerModelListener, ClassesModelListener {

    @FXML
    private Button backButton;
    @FXML
    private Button joinClassButton;
    @FXML
    private Button quitClassButton;

    private final ExplorerModel explorerModel;
    private final ClassesModel classesModel;

    public FxMyClassesExplorerTopBarView(FxMyClassesExplorerTopBarController controller, ExplorerModel explorerModel, ClassesModel classesModel) {
        super(controller);

        this.explorerModel = explorerModel;
        this.classesModel = classesModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/MyClassesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));
        subscribe(classesModel.addListener(this));

        backButton.setOnAction(_ -> controller.onBackButtonClicked());
        joinClassButton.setOnAction(_ -> controller.onJoinClassButtonClicked());
        quitClassButton.setOnAction(_ -> controller.onQuitClassButtonClicked());
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        setEnableSelectButtons(false);
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        selectedClassMode(false);
        setEnableSelectButtons(false);
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        setEnableSelectButtons(true);
    }

    @Override
    public void onItemDeSelected() {
        setEnableSelectButtons(false);
    }

    @Override
    public void classesUpdated(List<ClassEntity> classes) {
        selectedClassMode(false);
    }

    @Override
    public void selectedClassUpdated(ClassEntity selectedClass, List<ClassNoteEntity> selectedClassNotes) {
        selectedClassMode(selectedClass != null || selectedClassNotes != null);
    }

    private void setEnableSelectButtons(boolean shouldEnable) {
        updateUI(() -> quitClassButton.setDisable(!shouldEnable));
    }

    private void selectedClassMode(boolean isAClassSelected) {
        updateUI(() -> {
            show(backButton, isAClassSelected);
            show(joinClassButton, !isAClassSelected);
            show(quitClassButton, !isAClassSelected);
        });
    }

    private void show(Button button, boolean shouldShow) {
        button.setManaged(shouldShow);
        button.setVisible(shouldShow);
    }
}
