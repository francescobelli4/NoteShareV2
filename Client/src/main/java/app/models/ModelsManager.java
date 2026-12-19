package app.models;

import app.models.usermodel.UserModelListener;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;

public class ModelsManager {

    public ModelsManager(Models models) {

        models.userModel().addListener(new UserModelListener() {
            @Override
            public void onLoggedIn() {
                // No-op
            }

            @Override
            public void onLoggedOut() {
                // https://www.happycoders.eu/java/records/ for info about RecordComponents
                for (RecordComponent component : models.getClass().getRecordComponents()) {

                    if (Model.class.isAssignableFrom(component.getType())) {
                        try {
                            Model model = (Model) component.getAccessor().invoke(models);
                            if (model != null) model.reset();
                        } catch (IllegalAccessException | InvocationTargetException e) {
                            // No-op
                        }
                    }
                }
            }
        });
    }
}
