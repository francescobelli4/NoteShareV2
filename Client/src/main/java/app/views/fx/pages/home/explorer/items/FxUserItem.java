package app.views.fx.pages.home.explorer.items;

import app.entities.UserEntity;
import app.utils.Locales;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.FxExplorerItem;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.TextAlignment;

import java.util.Locale;

public class FxUserItem extends FxExplorerItem {

    public FxUserItem(UserEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

        getStyleClass().add("explorer-user-item");

        ImageView imageView = new ImageView(ExplorerItemIcon.USER.getImage());
        imageView.setFitWidth(56);
        imageView.setFitHeight(56);
        imageView.setPreserveRatio(true);

        Label name = new Label(entity.getName());
        name.setWrapText(true);
        name.setMaxWidth(Double.MAX_VALUE);
        name.setAlignment(Pos.CENTER);
        name.setTextAlignment(TextAlignment.CENTER);

        Label role = new Label(Locales.get(entity.getRole().toString().toLowerCase(Locale.ROOT)));
        role.setWrapText(true);
        role.setMaxWidth(Double.MAX_VALUE);
        role.setAlignment(Pos.CENTER);
        role.setTextAlignment(TextAlignment.CENTER);

        getChildren().addAll(imageView, name, role);
    }
}
