package app.views.fx.pages.home.explorer;

import app.entities.*;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.models.usermodel.UserModel;
import app.models.usermodel.UserModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxExplorerController;
import app.views.fx.pages.home.explorer.items.*;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


public class FxExplorerView extends FxView<FxExplorerController> implements ExplorerModelListener, UserModelListener {

    private final Supplier<FxLibraryExplorerTopBarView> libraryExplorerTopBarViewSupplier;
    private final Supplier<FxStoreExplorerTopBarView> storeExplorerTopBarViewSupplier;
    private final Supplier<FxMyListingsExplorerTopBarView> myListingsExplorerTopBarViewSupplier;
    private final Supplier<FxBoughtNotesExplorerTopBarView> boughtNotesExplorerTopBarViewSupplier;
    private final Supplier<FxUsersExplorerTopBarView> usersExplorerTopBarViewSupplier;
    private final Supplier<FxReportedNotesExplorerTopBarView> reportedNotesExplorerTopBarViewSupplier;
    private final Supplier<FxManageClassesExplorerTopBarView> manageClassesExplorerTopBarViewSupplier;
    private final Supplier<FxMyClassesExplorerTopBarView> myClassesExplorerTopBarViewSupplier;
    private FxView<?> topBarView;
    private ExplorerMode currentMode;

    @FXML
    private StackPane topBarContainer;
    @FXML
    private Label emptyLabel;
    @FXML
    private FlowPane itemsPane;

    private final ExplorerModel explorerModel;
    private final UserModel userModel;
    private final Map<ExplorerItemEntity, FxExplorerItem> items = new HashMap<>();

    public FxExplorerView(
            FxExplorerController controller, ExplorerModel explorerModel, UserModel userModel,
            Supplier<FxLibraryExplorerTopBarView> libraryExplorerTopBarViewSupplier,
            Supplier<FxStoreExplorerTopBarView> storeExplorerTopBarViewSupplier,
            Supplier<FxMyListingsExplorerTopBarView> myListingsExplorerTopBarViewSupplier,
            Supplier<FxBoughtNotesExplorerTopBarView> boughtNotesExplorerTopBarViewSupplier,
            Supplier<FxUsersExplorerTopBarView> usersExplorerTopBarViewSupplier,
            Supplier<FxReportedNotesExplorerTopBarView> reportedNotesExplorerTopBarViewSupplier,
            Supplier<FxManageClassesExplorerTopBarView> manageClassesExplorerTopBarViewSupplier,
            Supplier<FxMyClassesExplorerTopBarView> myClassesExplorerTopBarViewSupplier
    )
    {
        super(controller);
        this.explorerModel = explorerModel;
        this.userModel = userModel;
        this.libraryExplorerTopBarViewSupplier = libraryExplorerTopBarViewSupplier;
        this.storeExplorerTopBarViewSupplier = storeExplorerTopBarViewSupplier;
        this.myListingsExplorerTopBarViewSupplier = myListingsExplorerTopBarViewSupplier;
        this.boughtNotesExplorerTopBarViewSupplier = boughtNotesExplorerTopBarViewSupplier;
        this.usersExplorerTopBarViewSupplier = usersExplorerTopBarViewSupplier;
        this.reportedNotesExplorerTopBarViewSupplier = reportedNotesExplorerTopBarViewSupplier;
        this.manageClassesExplorerTopBarViewSupplier = manageClassesExplorerTopBarViewSupplier;
        this.myClassesExplorerTopBarViewSupplier = myClassesExplorerTopBarViewSupplier;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/Explorer.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));
        subscribe(userModel.addListener(this));

        explorerModel.setMode(ExplorerMode.LIBRARY);
    }

    private void update(List<ExplorerItemEntity> newItems) {

        itemsPane.getChildren().clear();
        items.clear();

        for (ExplorerItemEntity item : newItems) {

            FxExplorerItem fxItem = switch (item) {
                case LibraryFolderEntity libFolder -> new FxLibraryFolderItem(libFolder, () -> controller.onItemClicked(item), () -> controller.onItemDoubleClicked(item));
                case LibraryNoteEntity libNote -> new FxLibraryNoteItem(libNote, () -> controller.onItemClicked(item), () -> controller.onItemDoubleClicked(item));
                case StoreListingEntity storeListing -> {
                    Runnable onDoubleClick = currentMode == ExplorerMode.STORE
                            ? () -> controller.onItemDoubleClicked(storeListing)
                            : () -> {/* No-op */};

                    yield new FxStoreListingItem(storeListing, () -> controller.onItemClicked(item), onDoubleClick);
                }
                case BoughtNoteEntity boughtNote -> new FxBoughtNoteItem(boughtNote, () -> controller.onItemClicked(item), () -> {});
                case UserEntity user -> new FxUserItem(user, () -> controller.onItemClicked(item), () -> {});
                case ReportedListingEntity reportedListing -> new FxReportedListingItem(reportedListing, () -> controller.onItemClicked(item), () -> controller.onItemDoubleClicked(item));
                case ClassEntity classEntity -> new FxClassItem(classEntity, () -> controller.onItemClicked(item), () -> controller.onItemDoubleClicked(item));
                case ClassNoteEntity classNoteEntity -> new FxClassNoteItem(classNoteEntity, () -> controller.onItemClicked(item), () -> controller.onItemDoubleClicked(item));
            };

            items.put(item, fxItem);
            itemsPane.getChildren().add(fxItem);
        }

        boolean empty = itemsPane.getChildren().isEmpty();
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);
    }


    @Override
    protected void onClose() {
        // Still not done :D
    }


    @Override
    public void itemsUpdated(List<ExplorerItemEntity> newItems) {
        updateUI(() -> update(newItems));
    }

    @Override
    public void explorerModeUpdated(ExplorerMode mode) {
        if (currentMode == mode) return;

        currentMode = mode;

        updateUI(() -> {
            updateTopBar();
            update(new ArrayList<>());

            switch (mode) {
                case LIBRARY -> controller.onLibraryModeSet();
                case STORE -> controller.onStoreModeSet();
                case MY_LISTINGS -> controller.onMyListingsModeSet();
                case BOUGHT_NOTES -> controller.onBoughtNotesModeSet();
                case USERS -> controller.onUsersModeSet();
                case REPORTED_LISTINGS -> controller.onReportedNotesModeSet();
                case MANAGE_CLASSES -> controller.onManageClassesModeSet();
                case MY_CLASSES -> controller.onMyClassesModeSet();
                default -> {
                    // No-op
                }
            }
        });
    }

    @Override
    public void onItemSelected(ExplorerItemEntity itemEntity) {
        items.values().forEach(fxItem -> fxItem.setSelected(false));
        items.get(itemEntity).setSelected(true);
    }

    @Override
    public void onItemDeSelected() {
        items.values().forEach(fxItem -> fxItem.setSelected(false));
    }

    private void updateTopBar() {
        switch (currentMode) {
            case LIBRARY -> setTopBar(libraryExplorerTopBarViewSupplier.get());
            case STORE -> setTopBar(storeExplorerTopBarViewSupplier.get());
            case MY_LISTINGS -> setTopBar(myListingsExplorerTopBarViewSupplier.get());
            case BOUGHT_NOTES -> setTopBar(boughtNotesExplorerTopBarViewSupplier.get());
            case USERS -> setTopBar(usersExplorerTopBarViewSupplier.get());
            case REPORTED_LISTINGS -> setTopBar(reportedNotesExplorerTopBarViewSupplier.get());
            case MANAGE_CLASSES -> setTopBar(manageClassesExplorerTopBarViewSupplier.get());
            case MY_CLASSES -> setTopBar(myClassesExplorerTopBarViewSupplier.get());
            default -> clearTopBar();
        }
    }

    private void setTopBar(FxView<?> view) {
        clearTopBar();

        topBarView = view;
        addChild(view);
        topBarContainer.getChildren().setAll(view.getRoot());
    }

    private void clearTopBar() {

        if (topBarView != null) {
            removeChild(topBarView);
            topBarView = null;
        }

        topBarContainer.getChildren().clear();
    }

    @Override
    public void onLoggedIn() {
        switch (userModel.getRole()) {
            case STUDENT -> explorerModel.setMode(ExplorerMode.LIBRARY);
            case TEACHER -> explorerModel.setMode(ExplorerMode.MANAGE_CLASSES);
            case MODERATOR -> explorerModel.setMode(ExplorerMode.USERS);
        }
    }

    @Override
    public void onLoggedOut() {
        explorerModel.setMode(ExplorerMode.LIBRARY);
    }
}
