package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ShowCompletedOrdersAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;

    @Override
    public void execute() throws IOException {
        SortOrder sort = input.choose("Сортировка:", List.of(SortOrder.values()));
        LocalDate from = input.readDate("С какой даты:");
        LocalDate to = input.readDate("По какую дату:");

        shop.getCompletedOrders(from,to,sort).forEach(System.out::println);
    }
}
