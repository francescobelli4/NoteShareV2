package app.views.fx.graphiccontrollers.home.explorer;

import app.appcontrollers.LibraryController;
import app.appcontrollers.NotificationController;
import app.appcontrollers.StoreController;
import app.exceptions.LibraryException;
import app.exceptions.StoreException;
import app.utils.Locales;
import app.utils.dialogs.DialogSpecs;
import app.views.GraphicController;
import app.views.fx.FxNavigator;
import app.views.fx.FxViewFactory;
import app.views.fx.pages.dialog.FxDialogView;
import errors.ReportListingError;
import errors.ReviewListingError;
import utils.ReportReason;
import utils.StoreRules;

import java.util.*;

public class FxBoughtNotesExplorerTopBarController implements GraphicController {

    private final FxViewFactory factory;
    private final FxNavigator navigator;
    private final StoreController storeController;
    private final LibraryController libraryController;
    private final NotificationController notificationController;

    private final String errorTitle = Locales.get("error");
    private final String successTitle = Locales.get("success");

    public FxBoughtNotesExplorerTopBarController(FxViewFactory factory, FxNavigator navigator, StoreController storeController, LibraryController libraryController, NotificationController notificationController) {
        this.factory = factory;
        this.navigator = navigator;
        this.storeController = storeController;
        this.libraryController = libraryController;
        this.notificationController = notificationController;
    }

    public void onReportButtonClicked() {

        FxDialogView reportDialog = factory.createFxDialogView();

        Map<String, ReportReason> labelToReason = new HashMap<>();
        for (ReportReason reportReason : ReportReason.values()) {
            labelToReason.put(Locales.get("ReportReason." + reportReason.name().toUpperCase()), reportReason);
        }

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addComboBox("reason", new ArrayList<>(labelToReason.keySet()));

        reportDialog.populate(Locales.get("report"), dialogSpecs, output -> {

            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReportListingError.REPORT_NULL_VALUE));
                return;
            }

            String reportLabel = output.get("reason");
            if (reportLabel == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReportListingError.REPORT_NULL_VALUE));
                return;
            }

            ReportReason reportReason = labelToReason.get(reportLabel);
            if (reportReason == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReportListingError.FAILED_PARSING_REPORT));
                return;
            }

            storeController.performReportSelectedListing(reportReason)
                    .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("note_reported")))
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof StoreException storeException) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
                        }

                        return null;
                    });
        });

        navigator.showOverlay(reportDialog);
    }

    public void onReviewButtonClicked() {

        FxDialogView reviewDialog = factory.createFxDialogView();

        DialogSpecs dialogSpecs = new DialogSpecs();
        dialogSpecs.addComboBox("rating", new ArrayList<>(List.of("0", "1", "2", "3", "4", "5")));

        reviewDialog.populate(Locales.get("review"), dialogSpecs, output -> {

            if (output == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReviewListingError.REVIEW_VALUE_NULL));
                return;
            }

            String rev = output.get("rating");
            if (rev == null) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReviewListingError.REVIEW_VALUE_NULL));
                return;
            }

            int ratingVal;

            try {
                ratingVal = Integer.parseInt(rev);
            } catch (NumberFormatException _) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(ReviewListingError.FAILED_PARSING_VALUE));
                return;
            }

            Optional<ReviewListingError> err = StoreRules.isReviewValid(ratingVal);
            if (err.isPresent()) {
                notificationController.showError(errorTitle, Locales.getErrorLabel(err.get()));
                return;
            }

            storeController.performReviewSelectedListing(ratingVal)
                    .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("note_reviewed")))
                    .exceptionally(error -> {
                        Throwable cause = error.getCause() != null ? error.getCause() : error;

                        if (cause instanceof StoreException storeException) {
                            notificationController.showError(errorTitle, Locales.getErrorLabel(storeException.getStoreError()));
                        }

                        return null;
                    });
        });

        navigator.showOverlay(reviewDialog);
    }

    public void onAddToLibraryButtonClicked() {
        try {
            libraryController.addSelectedPurchasedNoteToLibrary()
                    .thenRun(() -> notificationController.showSuccess(successTitle, Locales.get("note_added")))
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
