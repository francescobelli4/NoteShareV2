package app.appcontrollers;

import app.models.viewermodel.ViewerModel;
import app.utils.PDFObject;
import app.utils.PDFRenderer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ViewerControllerTest {

    private ViewerModel viewerModel;
    private ViewerController viewerController;

    @BeforeEach
    void setUp() {
        viewerModel = mock(ViewerModel.class);
        viewerController = new ViewerController(viewerModel);
    }

    @Test
    void openPDF() throws IOException {

        File f = new File("testFile.pdf");
        PDFObject pdfObject = new PDFObject(new ArrayList<>());

        try (MockedConstruction<PDFRenderer> mockedConstruction = mockConstruction(
                PDFRenderer.class,
                (renderer, _) -> when(renderer.open(any())).thenReturn(pdfObject))
        ) {

            viewerController.openPDF(f);

            verify(mockedConstruction.constructed().getFirst()).open(f);
            verify(viewerModel).pdfOpened(pdfObject);
        }
    }

    @Test
    void renderRange() throws IOException {
        File f = new File("testFile.pdf");
        PDFObject pdfObject = new PDFObject(new ArrayList<>());

        try (MockedConstruction<PDFRenderer> mockedConstruction = mockConstruction(
                PDFRenderer.class,
                (renderer, _) -> when(renderer.open(any())).thenReturn(pdfObject))
        ) {

            viewerController.openPDF(f);
            viewerController.renderRange(5);

            PDFRenderer renderer = mockedConstruction.constructed().getFirst();

            verify(renderer).open(f);
            verify(renderer).renderRange(5);
        }
    }

    @Test
    void pageRendered() {
        byte[] image = new byte[3];
        viewerController.pageRendered(2, image);
        verify(viewerModel).pageRendered(2, image);
    }

    @Test
    void pageDeleted() {
        viewerController.pageDeleted(2);
        verify(viewerModel).pageDeleted(2);
    }

    @Test
    void closeNote() throws IOException {
        File f = new File("testFile.pdf");
        PDFObject pdfObject = new PDFObject(new ArrayList<>());

        try (MockedConstruction<PDFRenderer> mockedConstruction = mockConstruction(
                PDFRenderer.class,
                (renderer, _) -> when(renderer.open(any())).thenReturn(pdfObject))
        ) {

            viewerController.openPDF(f);
            viewerController.closeNote();

            PDFRenderer renderer = mockedConstruction.constructed().getFirst();

            verify(renderer).open(f);
            verify(renderer).destroy();
        }
    }
}