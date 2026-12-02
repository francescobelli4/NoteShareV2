package app.views.fx.pages.home.explorer.widgets;

import app.utils.Locales;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class FxRatingBox extends HBox {

    public FxRatingBox(double averageRating, int ratingsNumber) {
        super(3);
        getStyleClass().add("rating-box");
        setAlignment(Pos.CENTER);

        String average = ratingsNumber == 0 ? "-" : "" + averageRating;

        Label star = new Label("★");
        Label averageLabel = new Label(average);
        Label countLabel = new Label("(" + ratingsNumber + ")");

        getChildren().addAll(star, averageLabel, countLabel);
    }
}
