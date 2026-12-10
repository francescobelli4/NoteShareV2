package app.utils.dialogs;

import javafx.scene.control.TextFormatter;

public class DialogNumberField extends DialogField {

    private final String prompt;
    private final int maxNumber;

    public DialogNumberField(String id, String prompt, int maxNumber) {
        super(id);
        this.prompt = prompt;
        this.maxNumber = maxNumber;
    }

    public String getPrompt() {
        return prompt;
    }

    public int getMaxNumber() {
        return maxNumber;
    }

    public TextFormatter<String> getTextFormatter() {
        return new TextFormatter<>(change -> {

            try {
                int fullNum = Integer.parseInt(change.getControlNewText());
                if (fullNum <= maxNumber) return change;
            } catch (NumberFormatException _) {
                return null;
            }

            return null;
        });
    }
}
