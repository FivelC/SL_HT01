package controller.factory;

import view.IAction;

public interface IActionFactory {
    IAction createShowAction();


    IAction createRemoveAction();

    IAction importAction();

    IAction exportAction();
}
