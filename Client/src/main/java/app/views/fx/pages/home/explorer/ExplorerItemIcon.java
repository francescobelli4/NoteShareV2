package app.views.fx.pages.home.explorer;

import javafx.scene.image.Image;

import java.util.Objects;

public enum ExplorerItemIcon {

    FOLDER("folder.png"),
    NOTE("file.png"),
    USER("user_grey.png"),
    STAR("star.png"),
    COIN("coin.png"),
    ORDER_PRICE_UP("price_up.png"),
    ORDER_PRICE_DOWN("price_down.png"),
    ORDER_RATING_UP("rating_up.png"),
    ORDER_RATING_DOWN("rating_down.png"),
    ORDER_RATING_NUM_UP("rating_num_up.png"),
    ORDER_RATING_NUM_DOWN("rating_num_down.png"),
    REPORT("report.png");

    private final Image image;

    ExplorerItemIcon(String fileName) {
        this.image = new Image(Objects.requireNonNull(ExplorerItemIcon.class.getResource("/fxml/styles/icons/" + fileName), "Icon not found: " + fileName).toExternalForm());
    }

    public Image getImage() {
        return image;
    }
}
