package app.views.fx.pages.home.explorer;

import javafx.scene.layout.VBox;

public abstract class FxExplorerItem extends VBox {

    protected FxExplorerItem(Runnable onClick, Runnable onDoubleClick) {
        super(5);

        getStyleClass().add("explorer-item");

        setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) onDoubleClick.run();
            if (e.getClickCount() == 1) onClick.run();
        });
    }

    public void setSelected(boolean selected) {
        getStyleClass().remove("explorer-item-selected");
        if (selected) getStyleClass().add("explorer-item-selected");
    }
}
