package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.LibraryController;
import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.beans.CreateListingBean;
import app.entities.note.LocalNote;
import app.entities.note.NoteMetadata;
import app.exceptions.LibraryException;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.CreateListingError;
import errors.LibraryError;
import utils.LibraryRules;
import utils.StoreRules;

import java.util.Optional;

public class FxLibraryExplorerTopBarController implements GraphicController {

    private final LibraryController libraryController;
    private final StoreController storeController;
    private final NotificationController notificationController;
    private final FxViewFactory factory;
    private final FxNavigator navigator;

    private final String errorTitle = Locales.get("error");
    private final String successTitle = Locales.get("success");

    public FxLibraryExplorerTopBarController(LibraryController libraryController, StoreController storeController, NotificationController notificationController, FxViewFactory factory, FxNavigator navigator) {
        this.libraryController = libraryController;
        this.storeController = storeController;
        this.notificationController = notificationController;
        this.factory = factory;
        this.navigator = navigator;
    }

    public void loadLibrary() {
        libraryController.loadLibrary();
    }

    public void onNewNoteButtonPressed() {
        FxDialogView dialog = factory.createFxDialogView();
        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addTextField("name", Locales.get("dialog.note_name"));
        dialogSpecs.addFileChooser("chosen_file");

        dialog.populate(Locales.get("dialog.create_new_note"), dialogSpecs, output -> {

            String name = output.get("name");
            String chosenFile = output.get("chosen_file");

            Optional<LibraryError> nameError = LibraryRules.isNameValid(name);

            if (nameError.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(nameError.get(), name));
                return;
            }

            if (chosenFile == null) {
                notificationController.showError(errorTitle, Locales.get("dialog.file_not_chosen"));
                return;
            }

            try {
                NoteMetadata metadata = new LocalNote(chosenFile);
                libraryController.createNoteInActive(name, metadata);
                notificationController.showSuccess(successTitle, Locales.get("dialog.note_created", name));
            } catch (LibraryException libraryException) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(libraryException.getLibraryError(), name));
            }
        });

        navigator.showOverlay(dialog);
    }

    public void onNewFolderButtonPressed() {

        FxDialogView dialog = factory.createFxDialogView();
        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addTextField("name", Locales.get("dialog.folder_name"));

        dialog.populate(Locales.get("dialog.create_new_folder"), dialogSpecs, output -> {

            String name = output.get("name");

            Optional<LibraryError> nameError = LibraryRules.isNameValid(name);

            if (nameError.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(nameError.get(), name));
                return;
            }

            try {
                libraryController.createFolderInActive(name);
                notificationController.showSuccess(successTitle, Locales.get("dialog.folder_created", name));
            } catch (LibraryException libraryException) {
                notificationController.showError(errorTitle,  Locales.getErrorLabel(libraryException.getLibraryError(), name));
            }
        });

        navigator.showOverlay(dialog);
    }

    public void onBackButtonClicked() {
        libraryController.goBackToParentFolder();
    }

    public void onCopyButtonPressed() {
        libraryController.setClipboardItem();
    }

    public void onPasteButtonPressed() {

        try {
            libraryController.pasteClipboardIntoActive();
        } catch (LibraryException libraryException) {
            notificationController.showError(errorTitle, Locales.getErrorLabel(libraryException.getLibraryError(), libraryException.getCausingItemName()));
        }
    }

    public void onDeleteButtonPressed() {
        libraryController.deleteSelectedItem();
    }

    public void onSellButtonPressed() {
        FxDialogView dialog = factory.createFxDialogView();
        DialogSpecs dialogSpecs = new DialogSpecs();

        dialogSpecs.addTextField("listing_name", Locales.get("dialog.listing_name"));
        dialogSpecs.addNumberField("listing_price", Locales.get("dialog.listing_price"), StoreRules.PRICE_MAX);
        dialogSpecs.addTextField("listing_description", Locales.get("dialog.listing_description"));

        dialog.populate(Locales.get("dialog.create_listing"), dialogSpecs, output -> {

            String listingName = output.get("listing_name");
            String listingDescription = output.get("listing_description");
            int listingPrice = -1;

            try {
                listingPrice = Integer.parseInt(output.get("listing_price"));
            } catch (NumberFormatException _) {
                notificationController.showError(errorTitle, Locales.get("CreateListingError.PRICE_NOT_VALID"));
            }

            if (listingDescription == null) {
                listingDescription = "";
            }

            Optional<CreateListingError> err = checkForErrors(listingName, listingPrice);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            CreateListingBean createListingBean = new CreateListingBean(listingName, listingPrice, listingDescription);
            try {
                storeController.performCreateListing(createListingBean)
                        .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("listing_created")))
                        .exceptionally(error -> {

                            Throwable cause = error.getCause() != null ? error.getCause() : error;

                            if (cause instanceof StoreException storeException) {
                                notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
                            }

                            return null;
                        }
                );
            } catch (StoreException e) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(e.getStoreError()));
            }
        });

        navigator.showOverlay(dialog);
    }

    private Optional<CreateListingError> checkForErrors(String listingName, int listingPrice) {

        Optional<CreateListingError> listingNameError = StoreRules.isNameValid(listingName);
        if (listingNameError.isPresent()) return listingNameError;
        return StoreRules.isPriceValid(listingPrice);
    }

    public void onDownloadButtonPressed() {
        try {
            libraryController.downloadNoteFile()
                    .thenRun(() -> notificationController.showSuccess(Locales.get("success"), Locales.get("note_downloaded")))
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof LibraryException err) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(err.getLibraryError()));
                        }
                        return null;
                    });
        } catch (LibraryException e) {
            notificationController.showError(errorTitle, Locales.getErrorLabel(e.getLibraryError()));
        }
    }
}
