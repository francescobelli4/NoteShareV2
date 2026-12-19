package app.models.viewermodel;

import app.utils.PDFObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ViewerModelTest {

    private static final ViewerModel VIEWER_MODEL = new ViewerModel();

    private static ViewerModelListener viewerModelListener;

    @BeforeAll
    static void beforeAll() {
        viewerModelListener = mock(ViewerModelListener.class);
        VIEWER_MODEL.addListener(viewerModelListener);
    }

    @Test
    void pdfOpened() {
        PDFObject pdfObject = mock(PDFObject.class);
        VIEWER_MODEL.pdfOpened(pdfObject);
        verify(viewerModelListener).onPdfOpened(any(PDFObject.class));
    }

    @Test
    void pageRendered() {
        byte[] bytes = new byte[1];
        VIEWER_MODEL.pageRendered(1, bytes);
        verify(viewerModelListener).onPageRendered(1, bytes);
    }

    @Test
    void pageDeleted() {
        VIEWER_MODEL.pageDeleted(1);
        verify(viewerModelListener).onPageDeleted(1);
    }
}