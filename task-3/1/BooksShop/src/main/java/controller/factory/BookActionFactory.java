package controller.factory;

import controller.action.*;
import reflection.di.Inject;
import view.IAction;

public class BookActionFactory implements IActionFactory {
    @Inject
    private ShowBooksAction showBooksAction;
    @Inject
    private StoreBookAction storeBookAction;
    @Inject
    private RemoveBookAction removeBookAction;
    @Inject
    private ImportBookAction importBookAction;
    @Inject
    private ExportBookAction exportBookAction;

    @Override
    public IAction createShowAction() {
        return showBooksAction;
    }

    public IAction createAddAction() {
        return storeBookAction;
    }

    @Override
    public IAction createRemoveAction() {
        return removeBookAction;
    }

    @Override
    public IAction importAction() {
        return importBookAction;
    }

    @Override
    public IAction exportAction() {
        return exportBookAction;
    }
}
