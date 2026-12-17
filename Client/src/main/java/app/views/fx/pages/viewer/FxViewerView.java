package app.views.fx.pages.viewer;

import app.entities.LibraryNoteEntity;
import app.models.viewermodel.ViewerModel;
import app.models.viewermodel.ViewerModelListener;
import app.utils.PDFObject;
import app.utils.PageInfo;
import app.utils.ScrollbarManager;
import app.utils.Utils;
import app.views.fx.FxView;
import app.views.fx.graphiccontrollers.viewer.FxViewerController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FxViewerView extends FxView<FxViewerController> implements ViewerModelListener {

    private static final double SPACING = 16;

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private VBox pagesBox;
    @FXML
    private Button closeButton;
    @FXML
    private Label pageCounterLabel;

    private final ViewerModel viewerModel;
    private PDFObject pdfObject;
    private final ScrollbarManager scrollbarManager = new ScrollbarManager();
    private int mainPageIndex = 0;
    private final List<ImageView> pageViews = new ArrayList<>();

    public FxViewerView(FxViewerController controller, ViewerModel viewerModel) {
        super(controller);
        this.viewerModel = viewerModel;
    }

    @Override
    protected String getFxmlPath() {
        return "/fxml/viewer/Viewer.fxml";
    }

    @Override
    protected void onLoaded() {

        subscribe(viewerModel.addListener(this));

        pagesBox.setSpacing(SPACING);
        closeButton.setOnAction(_ -> controller.closeViewer());
    }

    @Override
    protected void onClose() {
        controller.onViewerClose();
    }

    @Override
    public void onFileRetrieved(File file) {
        controller.showPDF(file);
    }

    @Override
    public void onPdfOpened(PDFObject pdfObject) {

        this.pdfObject = pdfObject;

        prepareScrollbarManager(pdfObject);

        for (PageInfo pageInfo : pdfObject.pages()) {
            addPage(pageInfo);
        }

        scrollPane.vvalueProperty().addListener(_ -> onScroll());

        controller.onNewPageChanged(0);

        updatePageCounter();
    }

    @Override
    public void onPageRendered(int pageIndex, byte[] imageBytes) {
        Image image = new Image(new ByteArrayInputStream(imageBytes));
        updateUI(() -> pageViews.get(pageIndex).setImage(image));
    }

    @Override
    public void onPageDeleted(int pageIndex) {
        updateUI(() -> pageViews.get(pageIndex).setImage(null));
    }

    private void addPage(PageInfo pageInfo) {

        ImageView imageView = new ImageView();
        imageView.setFitWidth(pageInfo.widthPx());
        imageView.setFitHeight(pageInfo.heightPx());
        imageView.setPreserveRatio(true);

        StackPane page = new StackPane(imageView);
        page.getStyleClass().add("viewer-page");
        page.setPrefSize(pageInfo.widthPx(), pageInfo.heightPx());
        page.setMinSize(pageInfo.widthPx(), pageInfo.heightPx());
        page.setMaxSize(pageInfo.widthPx(), pageInfo.heightPx());

        pageViews.add(imageView);
        pagesBox.getChildren().add(page);
    }

    private void prepareScrollbarManager(PDFObject pdfObject) {
        double[] heights = new double[pdfObject.getPageCount()];
        heights[0] = 0;

        for (int i = 1; i < pdfObject.getPageCount(); i++) {
            heights[i] = heights[i-1] + SPACING + pdfObject.getPage(i-1).heightPx();
        }

        scrollbarManager.setHeights(heights);
    }

    private void onScroll() {
        // "Window height"
        double viewportHeight = scrollPane.getViewportBounds().getHeight();
        // The max amount of pixels that can be scrolled down with that "window height"
        double maxScrollablePixels = Math.max(0, pagesBox.getHeight() - viewportHeight);
        // The current amount of scrolled down pixels referring to the center of the window
        double currentY = (scrollPane.getVvalue() * maxScrollablePixels) + viewportHeight / 2.0;

        double min = scrollbarManager.getHeights()[mainPageIndex];
        double max = mainPageIndex + 1 >= pdfObject.getPageCount() ? Double.POSITIVE_INFINITY : scrollbarManager.getHeights()[mainPageIndex + 1];

        if (Utils.inInterval(currentY, min, max)) return;

        mainPageIndex = scrollbarManager.pageIndexForHeight(currentY);

        updatePageCounter();
        controller.onNewPageChanged(mainPageIndex);
    }

    private void updatePageCounter() {
        pageCounterLabel.setText((mainPageIndex + 1) + " / " + pdfObject.getPageCount());
    }
}
