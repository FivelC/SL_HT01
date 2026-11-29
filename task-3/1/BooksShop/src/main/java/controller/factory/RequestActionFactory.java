package controller.factory;

import controller.action.*;
import reflection.di.Inject;
import view.IAction;

public class RequestActionFactory implements IActionFactory{
    @Inject
    private ShowRequestsAction showRequestsAction;
    @Inject
    private CancelRequestAction cancelRequestAction;
    @Inject
    private ImportRequestAction importRequestAction;
    @Inject
    private ExportRequestAction exportRequestAction;

    @Override
    public IAction createShowAction() {
        return showRequestsAction;
    }

    @Override
    public IAction createRemoveAction() {
        return cancelRequestAction;
    }

    @Override
    public IAction importAction() {
        return importRequestAction;
    }

    @Override
    public IAction exportAction() {
        return exportRequestAction;
    }
}
