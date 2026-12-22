package app.views.fx.pages.overlays;

import app.entities.ReportedListingEntity;
import app.entities.StoreListingEntity;
import app.utils.Locales;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.overlays.FxListingInfoController;
import app.views.fx.graphiccontrollers.overlays.FxReportedListingInfoController;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.widgets.FxRatingBox;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import utils.ReportReason;

public class FxReportedListingInfoView extends FxView<FxReportedListingInfoController> {

    @FXML
    private Label titleLabel;
    @FXML
    private Button closeButton;
    @FXML
    private Label priceLabel;
    @FXML
    private Label sellerUsernameLabel;
    @FXML
    private HBox ratingContainer;
    @FXML
    private Label descriptionLabel;
    @FXML
    private Label reportsCountLabel;
    @FXML
    private VBox reportReasonsBox;
    @FXML
    private Button viewButton;

    public FxReportedListingInfoView(FxReportedListingInfoController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/overlays/ReportedListingInfo.fxml";
    }

    @Override
    protected void onLoaded() {
        closeButton.setOnAction(_ -> controller.onCloseButtonClicked());
    }

    public void setListing(ReportedListingEntity reportedListingEntity) {
        titleLabel.setText(reportedListingEntity.getName());
        priceLabel.setText(reportedListingEntity.getPrice() + "");
        sellerUsernameLabel.setText(reportedListingEntity.getSellerUsername());
        ratingContainer.getChildren().setAll(new FxRatingBox(reportedListingEntity.getAverageRating(), reportedListingEntity.getRatingsNumber()));
        descriptionLabel.setText(reportedListingEntity.getDescription());
        reportsCountLabel.setText(reportedListingEntity.getReports() + "");

        reportedListingEntity.getReportReasons().forEach((reportReason, amount) -> {
            HBox reportBox = createReportBox(reportReason, amount);
            reportReasonsBox.getChildren().add(reportBox);
        });

        viewButton.setOnAction(_ -> controller.onViewButtonClicked(reportedListingEntity.getId()));
    }

    @Override
    protected void onClose() {
        // No-op
    }

    private HBox createReportBox(ReportReason reportReason, Integer amount) {

        HBox priceBox = new HBox(5);
        priceBox.setAlignment(Pos.CENTER);

        Label priceLabel = new Label(Locales.get("ReportReason." + reportReason.name()) + ": " + amount);
        priceLabel.setWrapText(true);
        priceLabel.setMaxWidth(Double.MAX_VALUE);
        priceLabel.setAlignment(Pos.CENTER);
        priceLabel.setTextAlignment(TextAlignment.CENTER);

        ImageView reportIcon = new ImageView(ExplorerItemIcon.REPORT.getImage());
        reportIcon.setPreserveRatio(true);
        reportIcon.fitHeightProperty().bind(priceLabel.fontProperty().map(Font::getSize));

        priceBox.getChildren().setAll(reportIcon, priceLabel);

        return priceBox;
    }
}
