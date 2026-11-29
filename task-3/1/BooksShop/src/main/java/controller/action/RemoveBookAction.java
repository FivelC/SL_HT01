package controller.action;

import model.BookOperations;
import reflection.di.Inject;
import model.Book;
import model.SortBook;
import controller.Input;
import view.IAction;

public class RemoveBookAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;

    @Override
    public void execute() {
        Book book = input.choose("Какую книгу списать?", shop.getBooks(SortBook.NONE));
        if (book == null) {
            return;
        }
        try {
            shop.removeBook(book);
            System.out.println("Книга списана: " + book);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}
