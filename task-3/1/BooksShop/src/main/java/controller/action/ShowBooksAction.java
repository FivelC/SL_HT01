package controller.action;

import model.BookOperations;
import reflection.di.Inject;
import model.SortBook;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.util.List;

public class ShowBooksAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;

    @Override
    public void execute() throws IOException {
        SortBook sort = input.choose("Сортировка:", List.of(SortBook.values()));

        shop.getBooks(sort).forEach(System.out::println);
    }
}
