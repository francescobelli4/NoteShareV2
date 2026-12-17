package app.appcontrollers;

import app.daos.notefile.NoteFileDAO;
import app.entities.LibraryNoteEntity;
import app.models.viewermodel.ViewerModel;
import app.utils.PDFObject;
import app.utils.PDFRenderer;

import java.io.File;
import java.io.IOException;

/**
 * This controller is NOT testable at the moment because we can't mock the renderer!
 */
public class ViewerController {

    private final ViewerModel viewerModel;
    private final NoteFileDAO noteFileDAO;
    private PDFRenderer renderer;

    public ViewerController(ViewerModel viewerModel, NoteFileDAO noteFileDAO) {
        this.viewerModel = viewerModel;
        this.noteFileDAO = noteFileDAO;
    }

    public File getNoteFile(LibraryNoteEntity libraryNoteEntity) {
        return noteFileDAO.getFile(libraryNoteEntity);
    }

    /*public void openPDF(File file) throws IOException {
        renderer = new PDFRenderer(this::pageRendered, this::pageDeleted);
        PDFObject pdfObject = renderer.open(file);
        viewerModel.pdfOpened(pdfObject);
    }*/

    /**
     * This function should make the renderer render a range of pages. Rendered pages are then notified to the view
     * to be shown.
     * @param visiblePage the page that the user is watching
     */
    public void renderRange(int visiblePage) {
        renderer.renderRange(visiblePage);
    }

    /**
     * This function should be called from PDFRenderer when a page was rendered
     * @param pageIndex the rendered page index
     * @param image the rendered image
     */
    public void pageRendered(int pageIndex, byte[] image) {
        viewerModel.pageRendered(pageIndex, image);
    }

    /**
     * This function should be called from PDFRenderer when a page's image was deleted
     * @param pageIndex the rendered page index
     */
    public void pageDeleted(int pageIndex) {
        viewerModel.pageDeleted(pageIndex);
    }

    /**
     * This function should destroy the renderer
     */
    public void closeNote() {
        renderer.destroy();
    }
}
