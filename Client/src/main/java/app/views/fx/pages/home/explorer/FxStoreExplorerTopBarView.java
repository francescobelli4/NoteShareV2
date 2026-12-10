package app.views.fx.pages.home.explorer;

import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.home.explorer.FxStoreExplorerTopBarController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import utils.ListingQueryOrder;


public class FxStoreExplorerTopBarView extends FxView<FxStoreExplorerTopBarController> {

    @FXML
    private Button searchButton;
    @FXML
    private Button orderButton;
    @FXML
    private ImageView orderButtonImageView;
    @FXML
    private TextField searchTextField;

    public FxStoreExplorerTopBarView(FxStoreExplorerTopBarController controller) {
        super(controller);
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/home/StoreExplorerTopBar.fxml";
    }

    @Override
    protected void onLoaded() {

        searchButton.setOnAction(_ -> controller.onSearchButtonPressed(searchTextField.getText()));
        orderButton.setOnAction(_ -> updateUI(() -> updateOrderButtonImage(controller.onOrderButtonPressed())));
    }

    @Override
    protected void onClose() {
        // Still not done :D
    }

    private void updateOrderButtonImage(ListingQueryOrder listingQueryOrder) {

        switch (listingQueryOrder) {
            case BY_PRICE_UP -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_PRICE_UP.getImage());
            case BY_PRICE_DOWN -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_PRICE_DOWN.getImage());
            case BY_AVERAGE_RATING_UP -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_RATING_UP.getImage());
            case BY_AVERAGE_RATING_DOWN -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_RATING_DOWN.getImage());
            case BY_NUMBER_OF_RATINGS_UP -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_RATING_NUM_UP.getImage());
            case BY_NUMBER_OF_RATINGS_DOWN -> orderButtonImageView.setImage(ExplorerItemIcon.ORDER_RATING_NUM_DOWN.getImage());
        }
    }
}
