package app.views.fx.pages.overlays;

import app.entities.StoreListingEntity;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.overlays.FxListingInfoController;
import app.views.fx.pages.home.explorer.widgets.FxRatingBox;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class FxListingInfoView extends FxView<FxListingInfoController> {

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
    private Button buyButton;

    public FxListingInfoView(FxListingInfoController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/overlays/ListingInfo.fxml";
    }

    @Override
    protected void onLoaded() {
        closeButton.setOnAction(_ -> controller.onCloseButtonClicked());
    }

    public void setListing(StoreListingEntity storeListingEntity) {
        titleLabel.setText(storeListingEntity.getName());
        priceLabel.setText(storeListingEntity.getPrice() + "");
        sellerUsernameLabel.setText(storeListingEntity.getSellerUsername());
        ratingContainer.getChildren().setAll(new FxRatingBox(storeListingEntity.getAverageRating(), storeListingEntity.getRatingsNumber()));
        descriptionLabel.setText(storeListingEntity.getDescription());

        buyButton.setOnAction(_ -> controller.onBuyButtonClicked(storeListingEntity));
    }

    @Override
    protected void onClose() {
        // No-op
    }
}
