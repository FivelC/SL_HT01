package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;

public class CompleteOrderAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;

    @Override
    public void execute() throws IOException {
        Order order = input.choose("Какой заказ выполнить?", shop.getOrders(SortOrder.NONE));
        if (order == null) {
            return;
        }
        try {
            shop.changeOrderStatus(order, OrderStatus.COMPLETED);
            System.out.println("Заказ выполнен: " + order);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
