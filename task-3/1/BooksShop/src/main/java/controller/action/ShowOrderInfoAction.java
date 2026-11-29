package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;
import view.OrderView;

import java.io.IOException;

public class ShowOrderInfoAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;
    @Inject
    private OrderView orderView;

    @Override
    public void execute() throws IOException {
        Order order = input.choose("Информацию о каком заказе получить?", shop.getOrders(SortOrder.NONE));
        if(order == null) return;

        System.out.println(orderView.format(order));

    }
}
