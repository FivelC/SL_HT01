package controller.action;

import persistence.SerializeShop;
import reflection.di.Inject;
import view.IAction;

import java.io.IOException;

public class SerializeAction implements IAction {
    @Inject
    private SerializeShop serializeShop;

    @Override
    public void execute() {
        try {
            serializeShop.serialize();
            System.out.println("Успешно сохранено в файл app_state.json");
        } catch (IOException e) {
            System.out.println("Не получилось сохранить магазин в app_state.json: " + e.getMessage());
        }
    }
}
