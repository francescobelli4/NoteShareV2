package app.models.viewermodel;

import app.utils.PDFObject;

import java.io.File;

public interface ViewerModelListener {
    void onPdfOpened(PDFObject pdfObject);
    void onPageRendered(int pageIndex, byte[] image);
    void onPageDeleted(int pageIndex);
}
