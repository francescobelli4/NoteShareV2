package app.views.fx.pages.home.explorer.items;

import app.entities.BoughtNoteEntity;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.FxExplorerItem;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class FxBoughtNoteItem extends FxExplorerItem {

    public FxBoughtNoteItem(BoughtNoteEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

        getStyleClass().add("explorer-bought-note-item");

        ImageView imageView = new ImageView(ExplorerItemIcon.NOTE.getImage());
        imageView.setFitWidth(56);
        imageView.setFitHeight(56);
        imageView.setPreserveRatio(true);

        Label label = new Label(entity.getName());
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);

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


        HBox priceBox = new HBox(5);
        priceBox.setAlignment(Pos.CENTER);

        Label priceLabel = new Label(entity.getPrice() + "");
        priceLabel.setWrapText(true);
        priceLabel.setMaxWidth(Double.MAX_VALUE);
        priceLabel.setAlignment(Pos.CENTER);
        priceLabel.setTextAlignment(TextAlignment.CENTER);

        ImageView coin = new ImageView(ExplorerItemIcon.COIN.getImage());
        coin.setPreserveRatio(true);
        coin.fitHeightProperty().bind(priceLabel.fontProperty().map(Font::getSize));

        priceBox.getChildren().setAll(coin, priceLabel);

        Label dateLabel = new Label(entity.getDate().toString());
        dateLabel.setWrapText(true);
        dateLabel.setMaxWidth(Double.MAX_VALUE);
        dateLabel.setAlignment(Pos.CENTER);
        dateLabel.setTextAlignment(TextAlignment.CENTER);

        getChildren().addAll(imageView, label, sellerBox, priceBox, dateLabel);
    }
}
