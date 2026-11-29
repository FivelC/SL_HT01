package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;

public class StoreBookAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;

    @Override
    public void execute() throws IOException {
        Book book = input.choose("Какую книгу добавить?", shop.getBooks(SortBook.NONE));
        if (book == null) {
            return;
        }
        try {
            shop.storeBook(book);
            System.out.println("Книга добавлена: " + book);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
