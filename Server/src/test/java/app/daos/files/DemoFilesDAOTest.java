package app.daos.files;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DemoFilesDAOTest {

    private DemoFilesDAO demoFileDAO;


    @BeforeEach
    void setUp() {
        demoFileDAO = new DemoFilesDAO();
    }

    @Test
    void saveListing() {

        assertTrue(demoFileDAO.saveFile("testId", new byte[2]));

        byte[] file = demoFileDAO.load("testId");

        assertNotNull(file);
        assertEquals(2, file.length);
    }

    @Test
    void saveListing_AlreadyExists() {
        assertTrue(demoFileDAO.saveFile("testId", new byte[2]));
        assertFalse(demoFileDAO.saveFile("testId", new byte[2]));
    }

    @Test
    void load_NotFound() {
        assertNull(demoFileDAO.load("fewiofjw"));
    }

    @Test
    void delete() {
        assertTrue(demoFileDAO.saveFile("testId", new byte[2]));
        assertTrue(demoFileDAO.delete("testId"));
        assertNull(demoFileDAO.load("fewiofjw"));
    }
}