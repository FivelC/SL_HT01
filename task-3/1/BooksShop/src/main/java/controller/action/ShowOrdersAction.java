package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.util.List;

public class ShowOrdersAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;

    @Override
    public void execute() throws IOException {
        SortOrder sort = input.choose("В каком порядке выдать?", List.of(SortOrder.values()));
        shop.getOrders(sort).forEach(System.out::println);

    }
}
