package app.views.fx.pages.home.explorer.items;

import app.entities.ReportedListingEntity;
import app.entities.StoreListingEntity;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.FxExplorerItem;
import app.views.fx.pages.home.explorer.widgets.FxRatingBox;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class FxReportedListingItem extends FxExplorerItem {

    public FxReportedListingItem(ReportedListingEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

        getStyleClass().add("explorer-reportedlisting-item");

        ImageView imageView = new ImageView(ExplorerItemIcon.NOTE.getImage());
        imageView.setFitWidth(56);
        imageView.setFitHeight(56);
        imageView.setPreserveRatio(true);

        Label label = new Label(entity.getName());
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);

        FxRatingBox ratingBox = new FxRatingBox(entity.getAverageRating(), entity.getRatingsNumber());

        HBox sellerBox = new HBox(5);
        sellerBox.setAlignment(Pos.CENTER);

        Label sellerLabel = new Label(entity.getSellerUsername());
        sellerLabel.setWrapText(true);
        sellerLabel.setMaxWidth(Double.MAX_VALUE);
        sellerLabel.setAlignment(Pos.CENTER);
        sellerLabel.setTextAlignment(TextAlignment.CENTER);

        ImageView user = new ImageView(ExplorerItemIcon.USER.getImage());
        user.setPreserveRatio(true);
        user.fitHeightProperty().bind(sellerLabel.fontProperty().map(Font::getSize));

        sellerBox.getChildren().setAll(user, sellerLabel);

        HBox priceBox = createPriceBox(entity.getPrice());

        HBox reportsBox = createReportsBox(entity.getReports());

        getChildren().addAll(imageView, label, ratingBox, sellerBox, priceBox, reportsBox);
    }

    private HBox createPriceBox(int price) {

        HBox priceBox = new HBox(5);
        priceBox.setAlignment(Pos.CENTER);

        Label priceLabel = new Label(price + "");
        priceLabel.setWrapText(true);
        priceLabel.setMaxWidth(Double.MAX_VALUE);
        priceLabel.setAlignment(Pos.CENTER);
        priceLabel.setTextAlignment(TextAlignment.CENTER);

        ImageView coin = new ImageView(ExplorerItemIcon.COIN.getImage());
        coin.setPreserveRatio(true);
        coin.fitHeightProperty().bind(priceLabel.fontProperty().map(Font::getSize));

        priceBox.getChildren().setAll(coin, priceLabel);

        return priceBox;
    }

    private HBox createReportsBox(int reports) {
        HBox reportsBox = new HBox(5);
        reportsBox.setAlignment(Pos.CENTER);

        Label reportsLabel = new Label(reports + "");
        reportsLabel.setWrapText(true);
        reportsLabel.setMaxWidth(Double.MAX_VALUE);
        reportsLabel.setAlignment(Pos.CENTER);
        reportsLabel.setTextAlignment(TextAlignment.CENTER);

        ImageView reportImage = new ImageView(ExplorerItemIcon.REPORT.getImage());
        reportImage.setPreserveRatio(true);
        reportImage.fitHeightProperty().bind(reportsLabel.fontProperty().map(Font::getSize));

        reportsBox.getChildren().setAll(reportImage, reportsLabel);

        return reportsBox;
    }
}
