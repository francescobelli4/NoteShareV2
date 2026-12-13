package app.views.fx.pages.home.explorer;

import app.entities.*;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import app.models.explorermodel.ExplorerModelListener;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxExplorerController;
import app.views.fx.pages.home.explorer.items.FxBoughtNoteItem;
import app.views.fx.pages.home.explorer.items.FxLibraryFolderItem;
import app.views.fx.pages.home.explorer.items.FxLibraryNoteItem;
import app.views.fx.pages.home.explorer.items.FxStoreListingItem;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


public class FxExplorerView extends FxView<FxExplorerController> implements ExplorerModelListener {

    private final Supplier<FxLibraryExplorerTopBarView> libraryExplorerTopBarViewSupplier;
    private final Supplier<FxStoreExplorerTopBarView> storeExplorerTopBarViewSupplier;
    private final Supplier<FxMyListingsExplorerTopBarView> myListingsExplorerTopBarViewSupplier;
    private final Supplier<FxBoughtNotesExplorerTopBarView> boughtNotesExplorerTopBarViewSupplier;
    private FxView<?> topBarView;
    private ExplorerMode currentMode;

    @FXML
    private StackPane topBarContainer;
    @FXML
    private Label emptyLabel;
    @FXML
    private FlowPane itemsPane;

    private final ExplorerModel explorerModel;
    private final Map<ExplorerItemEntity, FxExplorerItem> items = new HashMap<>();

    public FxExplorerView(
            FxExplorerController controller, ExplorerModel explorerModel,
            Supplier<FxLibraryExplorerTopBarView> libraryExplorerTopBarViewSupplier,
            Supplier<FxStoreExplorerTopBarView> storeExplorerTopBarViewSupplier,
            Supplier<FxMyListingsExplorerTopBarView> myListingsExplorerTopBarViewSupplier,
            Supplier<FxBoughtNotesExplorerTopBarView> boughtNotesExplorerTopBarViewSupplier)
    {
        super(controller);
        this.explorerModel = explorerModel;
        this.libraryExplorerTopBarViewSupplier = libraryExplorerTopBarViewSupplier;
        this.storeExplorerTopBarViewSupplier = storeExplorerTopBarViewSupplier;
        this.myListingsExplorerTopBarViewSupplier = myListingsExplorerTopBarViewSupplier;
        this.boughtNotesExplorerTopBarViewSupplier = boughtNotesExplorerTopBarViewSupplier;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/Explorer.fxml";
    }

    @Override
    protected void onLoaded() {
        subscribe(explorerModel.addListener(this));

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
        currentMode = mode;

        updateUI(() -> {
            updateTopBar();
            update(new ArrayList<>());

            switch (mode) {
                case LIBRARY -> controller.onLibraryModeSet();
                case STORE -> controller.onStoreModeSet();
                case MY_LISTINGS -> controller.onMyListingsModeSet();
                case BOUGHT_NOTES -> controller.onBoughtNotesModeSet();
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
}
