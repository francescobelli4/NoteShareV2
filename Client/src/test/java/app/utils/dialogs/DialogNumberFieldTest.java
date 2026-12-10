package app.utils.dialogs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DialogNumberFieldTest {

    private final DialogNumberField dialogNumberField = new DialogNumberField("testId", "testPrompt", 100);

    @Test
    void getPrompt() {
        assertEquals("testPrompt", dialogNumberField.getPrompt());
    }

    @Test
    void getMaxNumber() {
        assertEquals(100, dialogNumberField.getMaxNumber());
    }
}