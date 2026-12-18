package app.appcontrollers;

import app.entities.ExplorerItemEntity;
import app.entities.LibraryNoteEntity;
import app.entities.note.LocalNote;
import app.entities.note.NoteMetadata;
import app.models.explorermodel.ExplorerMode;
import app.models.explorermodel.ExplorerModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerControllerTest {

    private static final ExplorerModel explorerModel = new ExplorerModel();
    private static ExplorerController explorerController;

    @BeforeAll
    static void beforeAll() {
        explorerController = new ExplorerController(explorerModel);
    }

    @Test
    void itemClicked() {
        NoteMetadata noteMetadata = new LocalNote("path");
        ExplorerItemEntity explorerItemEntity = new LibraryNoteEntity("name", noteMetadata);
        explorerController.itemClicked(explorerItemEntity);
        assertEquals(explorerItemEntity, explorerModel.getSelectedItem());
    }

    @Test
    void setExplorerMode() {
        explorerController.setExplorerMode(ExplorerMode.MY_LISTINGS);
        assertEquals(ExplorerMode.MY_LISTINGS, explorerModel.getMode());
    }
}