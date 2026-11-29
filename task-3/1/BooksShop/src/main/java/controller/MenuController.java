package controller;

import reflection.di.Inject;
import view.Navigator;

public class MenuController {
    @Inject
    private Builder builder;
    @Inject
    private Input input;

    public void run() {
        builder.buildMenu();
        Navigator navigator = new Navigator(builder.getRootMenu());
        while (true) {
            navigator.printMenu();
            int choice = input.readInt("> ");
            navigator.navigate(choice);
        }
    }
}
