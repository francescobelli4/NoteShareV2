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
import app.views.fx.graphiccontrollers.home.explorer.FxManageClassesExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.util.List;


public class FxManageClassesExplorerTopBarView extends FxView<FxManageClassesExplorerTopBarController> implements ExplorerModelListener, ClassesModelListener {

    @FXML
    private Button backButton;
    @FXML
    private Button copyIdButton;
    @FXML
    private Button createClassButton;
    @FXML
    private Button deleteClassButton;
    @FXML
    private Button addNoteButton;
    @FXML
    private Button deleteNoteButton;

    private final ExplorerModel explorerModel;
    private final ClassesModel classesModel;

    public FxManageClassesExplorerTopBarView(FxManageClassesExplorerTopBarController controller, ExplorerModel explorerModel, ClassesModel classesModel) {
        super(controller);

        this.explorerModel = explorerModel;
        this.classesModel = classesModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/ManageClassesExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));
        subscribe(classesModel.addListener(this));

        createClassButton.setOnAction(_ -> controller.onCreateClassButtonClicked());
        deleteClassButton.setOnAction(_ -> controller.onDeleteClassButtonClicked());

        backButton.setOnAction(_ -> controller.onBackButtonClicked());
        copyIdButton.setOnAction(_ -> copyIdToClipboard());
        addNoteButton.setOnAction(_ -> controller.onAddNoteButtonClicked());
        deleteNoteButton.setOnAction(_ -> controller.onDeleteNoteButtonClicked());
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
        updateUI(() -> {
            deleteClassButton.setDisable(!shouldEnable);
            deleteNoteButton.setDisable(!shouldEnable);
        });
    }

    private void selectedClassMode(boolean isAClassSelected) {
        updateUI(() -> {
            show(backButton, isAClassSelected);
            show(copyIdButton, isAClassSelected);
            show(addNoteButton, isAClassSelected);
            show(deleteNoteButton, isAClassSelected);

            show(createClassButton, !isAClassSelected);
            show(deleteClassButton, !isAClassSelected);
        });
    }

    private void show(Button button, boolean shouldShow) {
        button.setManaged(shouldShow);
        button.setVisible(shouldShow);
    }

    private void copyIdToClipboard() {
        String classId = controller.getSelectedClassId();
        if (classId == null) return;

        ClipboardContent content = new ClipboardContent();
        content.putString(classId);
        Clipboard.getSystemClipboard().setContent(content);
    }
}
