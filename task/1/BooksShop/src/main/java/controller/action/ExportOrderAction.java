package controller.action;

import controller.Input;
import reflection.di.Inject;
import csv.BookCsv;
import csv.ExportCsv;
import csv.OrderCsv;
import model.*;
import view.IAction;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ExportOrderAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private OrderOperations shop;
    @Inject
    private ExportCsv exportCsv;
    @Inject
    private OrderCsv codec;

    @Override
    public void execute() throws IOException {
        String fileName = input.readLine("Имя файла: ");

        List<Order> orders = shop.getOrders(SortOrder.NONE);

        try {
            exportCsv.export(orders ,codec, Path.of(fileName));
            System.out.println("Экспорт: " +orders.size());
        } catch (IOException e) {
            System.out.println("Не получилось экспортировать: " +e.getMessage());
        }
    }
}
