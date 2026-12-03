package app.views.fx.pages.home.explorer.widgets;

import app.views.fx.pages.home.explorer.ExplorerItemIcon;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;


public class FxRatingBox extends HBox {

    public FxRatingBox(double averageRating, int ratingsNumber) {
        super(5);
        setAlignment(Pos.CENTER);

        String average = ratingsNumber == 0 ? "-" : "" + averageRating;
        Label averageLabel = new Label(average);
        Label countLabel = new Label("(" + ratingsNumber + ")");

        ImageView star = new ImageView(ExplorerItemIcon.STAR.getImage());
        star.setPreserveRatio(true);
        star.fitHeightProperty().bind(averageLabel.fontProperty().map(Font::getSize));

        getChildren().addAll(star, averageLabel, countLabel);
    }
}
