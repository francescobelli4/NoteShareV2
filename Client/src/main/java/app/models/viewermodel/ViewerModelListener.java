package app.models.viewermodel;

import app.utils.PDFObject;

import java.io.File;

public interface ViewerModelListener {
    void onFileRetrieved(File file);
    void onPdfOpened(PDFObject pdfObject);
    void onPageRendered(int pageIndex, byte[] image);
    void onPageDeleted(int pageIndex);
}
