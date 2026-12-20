package app.models.viewermodel;

import app.utils.PDFObject;

public interface ViewerModelListener {
    void onPdfOpened(PDFObject pdfObject);
    void onPageRendered(int pageIndex, byte[] image);
    void onPageDeleted(int pageIndex);
}
