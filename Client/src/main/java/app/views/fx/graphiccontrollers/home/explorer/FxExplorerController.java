package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.*;
import app.beans.GetClassNoteFileBean;
import app.beans.QueryListingsBean;
import app.entities.*;
import app.exceptions.ClassException;
import app.exceptions.LibraryException;
import app.exceptions.ModerationException;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.overlays.FxListingInfoView;
import app.views.fx.pages.overlays.FxReportedListingInfoView;
import app.views.fx.pages.viewer.FxViewerView;
import javafx.application.Platform;
import utils.ListingQueryOrder;

import java.io.File;

public class FxExplorerController implements GraphicController {

    private final ExplorerController explorerController;
    private final LibraryController libraryController;
    private final StoreController storeController;
    private final ModerationController moderationController;
    private final ClassesController classesController;
    private final NotificationController notificationController;
    private final FxNavigator navigator;
    private final FxViewFactory factory;

    private final String errorTitle = Locales.get("error");

    public FxExplorerController(ExplorerController explorerController, LibraryController libraryController, StoreController storeController, ModerationController moderationController, ClassesController classesController, NotificationController notificationController, FxNavigator navigator, FxViewFactory factory) {
        this.explorerController = explorerController;
        this.libraryController = libraryController;
        this.storeController = storeController;
        this.moderationController = moderationController;
        this.classesController = classesController;
        this.notificationController = notificationController;
        this.navigator = navigator;
        this.factory = factory;
    }

    public void onItemDoubleClicked(ExplorerItemEntity itemEntity) {

        switch (itemEntity) {

            case LibraryFolderEntity libFolder -> libraryController.setActiveFolder(libFolder);

            case LibraryNoteEntity libNote -> openNote(libNote);
            case StoreListingEntity storeListingEntity -> onListingDoubleClick(storeListingEntity);

            case BoughtNoteEntity _, UserEntity _ -> { /* No-op */ }

            case ReportedListingEntity reportedListing -> onReportedListingDoubleClick(reportedListing);

            case ClassEntity classEntity -> onClassDoubleClick(classEntity);

            case ClassNoteEntity classNoteEntity -> onClassNoteDoubleClick(classNoteEntity);
        }
    }

    private void onClassDoubleClick(ClassEntity classEntity) {

        classesController.performGetClassData(classEntity.getId())
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException e) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
                    }

                    return null;
                });
    }

    private void openNote(LibraryNoteEntity noteEntity) {

        libraryController.getFileFromNote(noteEntity).thenAccept(this::openViewer)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof LibraryException libraryException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(libraryException.getLibraryError()));
                    }

                    return null;
                });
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
                notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    private void onListingDoubleClick(StoreListingEntity storeListingEntity) {
        FxListingInfoView listingInfoView = factory.createFxListingInfoView();
        navigator.showOverlay(listingInfoView);
        listingInfoView.setListing(storeListingEntity);
    }

    private void onReportedListingDoubleClick(ReportedListingEntity reportedListing) {
        FxReportedListingInfoView reportedListingInfoView = factory.createFxReportedListingInfoView();
        navigator.showOverlay(reportedListingInfoView);
        reportedListingInfoView.setListing(reportedListing);
    }

    private void onClassNoteDoubleClick(ClassNoteEntity classNoteEntity) {

        GetClassNoteFileBean getClassNoteFileBean = new GetClassNoteFileBean(
                classNoteEntity.getClassId(),
                classNoteEntity.getId()
        );

        classesController.performGetClassNoteFile(getClassNoteFileBean)
                .thenAccept(this::openViewer)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException classException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                    }

                    return null;
                });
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
                notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    public void onBoughtNotesModeSet() {

        storeController.performGetBoughtNotes().exceptionally(error -> {

            Throwable cause = error.getCause() != null ? error.getCause() : error;

            if (cause instanceof StoreException storeException) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
            }

            return null;
        });
    }

    public void onUsersModeSet() {
        moderationController.performQueryUsers(null)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ModerationException e) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(e.getModerationError()));
                    }

                    return null;
                });
    }

    public void onReportedNotesModeSet() {
        moderationController.performQueryReportedListings(null)
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ModerationException e) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(e.getModerationError()));
                    }

                    return null;
                });
    }

    public void onManageClassesModeSet() {
        classesController.performGetCreatedClasses()
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException e) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(e.getClassError()));
                    }

                    return null;
                });
    }

    public void onMyClassesModeSet() {
        classesController.performGetJoinedClasses()
                .exceptionally(error -> {
                    Throwable cause = error.getCause() != null ? error.getCause() : error;

                    if (cause instanceof ClassException classException) {
                        notificationController.showError(errorTitle, Locales.getErrorLabel(classException.getClassError()));
                    }

                    return null;
                });
    }

    private void openViewer(File file) {

        Platform.runLater(() -> {
            FxViewerView fxViewerView = factory.createFxViewerView();
            navigator.showOverlay(fxViewerView);
            fxViewerView.setFile(file);
        });
    }
}
