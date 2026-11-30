package app.appcontrollers;

import app.models.explorermodel.ExplorerModel;
import app.models.storemodel.StoreModel;

public class StoreController {

    private final StoreModel storeModel;
    private final ExplorerModel explorerModel;

    public StoreController(StoreModel storeModel, ExplorerModel explorerModel) {
        this.storeModel = storeModel;
        this.explorerModel = explorerModel;
    }
}
