package controller.action;

import controller.Input;
import reflection.di.Inject;
import csv.ExportCsv;
import csv.OrderCsv;
import csv.RequestCsv;
import model.*;
import view.IAction;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class ExportRequestAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private RequestOperations shop;
    @Inject
    private ExportCsv exportCsv;
    @Inject
    private RequestCsv codec;

    @Override
    public void execute() throws IOException {
        String fileName = input.readLine("Имя файла: ");

        List<BookRequest> requests = shop.getRequests();

        try {
            exportCsv.export(requests ,codec, Path.of(fileName));
            System.out.println("Экспорт: " + requests.size());
        } catch (IOException e) {
            System.out.println("Не получилось экспортировать: " +e.getMessage());
        }
    }
}
