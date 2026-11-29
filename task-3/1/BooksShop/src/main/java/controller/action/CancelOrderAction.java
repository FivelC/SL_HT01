package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;

public class CancelOrderAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;

    @Override
    public void execute() throws IOException {
        Order order = input.choose("Какой заказ отменить?", shop.getOrders(SortOrder.NONE));
        if (order == null) {
            return;
        }
        try {
            shop.cancelOrder(order);
            System.out.println("Заказ отменён: " + order);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
