package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.time.LocalDate;

public class ShowTotalOrdersAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;

    @Override
    public void execute() throws IOException {
        LocalDate from = input.readDate("С какой даты:");
        LocalDate to = input.readDate("По какую дату:");

        System.out.println("Всего заказов в период: " + from + " - " + to + " : " + shop.getTotalOrders(from,to));
    }
}
