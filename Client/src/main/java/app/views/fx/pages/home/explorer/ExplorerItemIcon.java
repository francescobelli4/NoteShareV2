package app.views.fx.pages.home.explorer;

import javafx.scene.image.Image;

import java.util.Objects;

public enum ExplorerItemIcon {

    FOLDER("folder.png"),
    NOTE("file.png");

    private final Image image;

    ExplorerItemIcon(String fileName) {
        this.image = new Image(Objects.requireNonNull(ExplorerItemIcon.class.getResource("/fxml/styles/icons/" + fileName), "Icon not found: " + fileName).toExternalForm());
    }

    public Image getImage() {
        return image;
    }
}
