package app.views.fx.pages.home.explorer.items;

import app.entities.ClassEntity;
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

public class FxClassItem extends FxExplorerItem {

    public FxClassItem(ClassEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

        getStyleClass().add("explorer-class-item");

        ImageView imageView = new ImageView(ExplorerItemIcon.FOLDER.getImage());
        imageView.setFitWidth(56);
        imageView.setFitHeight(56);
        imageView.setPreserveRatio(true);

        Label name = new Label(entity.getName());
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        name.setAlignment(Pos.CENTER);
        name.setTextAlignment(TextAlignment.CENTER);

        getChildren().addAll(imageView, name);
    }
}
