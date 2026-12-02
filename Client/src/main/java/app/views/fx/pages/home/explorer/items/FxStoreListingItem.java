package app.views.fx.pages.home.explorer.items;

import app.entities.StoreListingEntity;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.FxExplorerItem;
import app.views.fx.pages.home.explorer.widgets.FxRatingBox;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.TextAlignment;

public class FxStoreListingItem extends FxExplorerItem {

    public FxStoreListingItem(StoreListingEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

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

        getChildren().addAll(imageView, label, ratingBox);
    }
}
