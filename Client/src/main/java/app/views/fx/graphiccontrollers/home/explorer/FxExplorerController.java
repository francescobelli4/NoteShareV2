package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.ExplorerController;
import app.appcontrollers.LibraryController;
import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.beans.QueryListingsBean;
import app.entities.*;
import app.entities.note.LocalNote;
import app.entities.note.PurchasedNote;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.store.FxListingInfoView;
import app.views.fx.pages.viewer.FxViewerView;
import utils.ListingQueryOrder;

public class FxExplorerController implements GraphicController {

    private final ExplorerController explorerController;
    private final LibraryController libraryController;
    private final StoreController storeController;
    private final NotificationController notificationController;
    private final FxNavigator navigator;
    private final FxViewFactory factory;

    public FxExplorerController(ExplorerController explorerController, LibraryController libraryController, StoreController storeController, NotificationController notificationController, FxNavigator navigator, FxViewFactory factory) {
        this.explorerController = explorerController;
        this.libraryController = libraryController;
        this.storeController = storeController;
        this.notificationController = notificationController;
        this.navigator = navigator;
        this.factory = factory;
    }

    public void onItemDoubleClicked(ExplorerItemEntity itemEntity) {

        switch (itemEntity) {

            case LibraryFolderEntity libFolder -> libraryController.setActiveFolder(libFolder);

            case LibraryNoteEntity libNote -> {

                switch (libNote.getMetadata()) {
                    case LocalNote localNote -> onLibraryLocalNoteDoubleClicked(libNote);
                }


            }

            case StoreListingEntity storeListingEntity -> onListingDoubleClick(storeListingEntity);

            case BoughtNoteEntity _ -> { /* No-op */}
        }
    }

    public void onItemClicked(ExplorerItemEntity itemEntity) {
        explorerController.itemClicked(itemEntity);
    }

    public void onLibraryModeSet() {
        libraryController.loadLibrary();
    }

    public void onStoreModeSet() {
        QueryListingsBean queryListingsBean = new QueryListingsBean(
          "",
          false,
          "",
          ListingQueryOrder.BY_AVERAGE_RATING_DOWN
        );

        storeController.performQueryListings(queryListingsBean).exceptionally(error -> {

            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof StoreException storeException) {
                notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    private void onListingDoubleClick(StoreListingEntity storeListingEntity) {
        FxListingInfoView listingInfoView = factory.createFxListingInfoView();
        navigator.showOverlay(listingInfoView);
        listingInfoView.setListing(storeListingEntity);
    }

    public void onMyListingsModeSet() {
        QueryListingsBean queryListingsBean = new QueryListingsBean(
                "",
                true,
                "",
                ListingQueryOrder.BY_AVERAGE_RATING_DOWN
        );

        storeController.performQueryMyListings(queryListingsBean).exceptionally(error -> {

            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof StoreException storeException) {
                notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    public void onBoughtNotesModeSet() {

        storeController.performGetBoughtNotes().exceptionally(error -> {

            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof StoreException storeException) {
                notificationController.showError(Locales.get("error"), Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    private void onLibraryLocalNoteDoubleClicked(LibraryNoteEntity libNote, LocalNote metadata) {
        FxViewerView fxViewerView = factory.createFxViewerView();
        navigator.showOverlay(factory.createFxViewerView());
        fxViewerView.setNote(libNote);
    }

    private void onLibraryPurchasedNoteDoubleClicked(LibraryNoteEntity libraryNote, PurchasedNote metadata) {

    }
}
