package controller.action;

import controller.Input;
import model.BookOperations;
import reflection.di.Inject;
import csv.BookCsv;
import csv.ExportCsv;
import csv.ICsv;
import model.Book;
import model.SortBook;
import view.IAction;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ExportBookAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;
    @Inject
    private ExportCsv exportCsv;
    @Inject
    private BookCsv codec;

    @Override
    public void execute() throws IOException {
        String fileName = input.readLine("Имя файла: ");

        List<Book> books = shop.getBooks(SortBook.NONE);

        try {
            exportCsv.export(books,codec, Path.of(fileName));
            System.out.println("Экспорт: " +books.size());
        } catch (IOException e) {
            System.out.println("Не получилось экспортировать: " +e.getMessage());
        }
    }
}
