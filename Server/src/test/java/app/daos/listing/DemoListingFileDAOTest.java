package app.daos.listing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoListingFileDAOTest {

    private DemoListingFileDAO demoListingFileDAO;


    @BeforeEach
    void setUp() {
        demoListingFileDAO = new DemoListingFileDAO();
    }

    @Test
    void saveListing() {

        assertTrue(demoListingFileDAO.saveListingFile("testId", new byte[2]));

        byte[] file = demoListingFileDAO.load("testId");

        assertNotNull(file);
        assertEquals(2, file.length);
    }

    @Test
    void saveListing_AlreadyExists() {
        assertTrue(demoListingFileDAO.saveListingFile("testId", new byte[2]));
        assertFalse(demoListingFileDAO.saveListingFile("testId", new byte[2]));
    }

    @Test
    void load_NotFound() {
        assertNull(demoListingFileDAO.load("fewiofjw"));
    }

    @Test
    void delete() {
        assertTrue(demoListingFileDAO.saveListingFile("testId", new byte[2]));
        assertTrue(demoListingFileDAO.delete("testId"));
        assertNull(demoListingFileDAO.load("fewiofjw"));
    }
}