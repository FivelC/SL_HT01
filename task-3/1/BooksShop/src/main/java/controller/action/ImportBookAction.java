package controller.action;

import controller.Input;
import reflection.di.Inject;
import csv.BookCsv;
import csv.ImportCsv;
import model.*;
import view.IAction;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

public class ImportBookAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;
    @Inject
    private ImportCsv importCsv;
    @Inject
    private BookCsv codec;

    @Override
    public void execute() throws IOException {
        String fileName = input.readLine("Имя файла: ");

        try {
            List<Book> items = importCsv.importing(Path.of(fileName), codec);
            shop.importBooks(items);
            System.out.println("Импортировано книг: " + items.size());
        } catch (NoSuchFileException e) {
            System.out.println("Файл не найден: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Импорт отменён, данные не изменены. " + e.getMessage());
        }
    }
}
