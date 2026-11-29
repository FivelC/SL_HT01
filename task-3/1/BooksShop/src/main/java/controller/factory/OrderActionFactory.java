package controller.factory;

import controller.action.*;
import reflection.di.Inject;
import view.IAction;

public class OrderActionFactory implements IActionFactory {
    @Inject
    private ShowOrdersAction showOrdersAction;
    @Inject
    private CreateOrderAction createOrderAction;
    @Inject
    private CancelOrderAction cancelOrderAction;
    @Inject
    private ImportOrderAction importOrderAction;
    @Inject
    private ExportOrderAction exportOrderAction;


    @Override
    public IAction createShowAction() {
        return showOrdersAction;
    }

    public IAction createAddAction() {
        return createOrderAction;
    }

    @Override
    public IAction createRemoveAction() {
        return cancelOrderAction;
    }

    @Override
    public IAction importAction() {
        return importOrderAction;
    }

    @Override
    public IAction exportAction() {
        return exportOrderAction;
    }
}
