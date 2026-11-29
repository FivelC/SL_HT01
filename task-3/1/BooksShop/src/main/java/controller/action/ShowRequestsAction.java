package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.util.List;

public class ShowRequestsAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private RequestOperations shop;

    @Override
    public void execute() throws IOException {
        SortRequest sort = input.choose("В каком порядке выдать?", List.of(SortRequest.values()));
        shop.getRequests(sort).forEach(System.out::println);
    }
}
