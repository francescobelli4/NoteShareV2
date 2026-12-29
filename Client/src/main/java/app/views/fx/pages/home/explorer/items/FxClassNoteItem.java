package app.views.fx.pages.home.explorer.items;

import app.entities.ClassNoteEntity;
import app.entities.LibraryNoteEntity;
import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import app.views.fx.pages.home.explorer.FxExplorerItem;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.text.TextAlignment;

public class FxClassNoteItem extends FxExplorerItem {

    public FxClassNoteItem(ClassNoteEntity entity, Runnable onClick, Runnable onDoubleClick) {
        super(onClick, onDoubleClick);

        getStyleClass().add("explorer-library-item");

        ImageView imageView = new ImageView(ExplorerItemIcon.NOTE.getImage());
        imageView.setFitWidth(56);
        imageView.setFitHeight(56);
        imageView.setPreserveRatio(true);

        Label label = new Label(entity.getName());
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);

        getChildren().addAll(imageView, label);
    }
}
