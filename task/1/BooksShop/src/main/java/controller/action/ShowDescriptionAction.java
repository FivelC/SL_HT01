package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;

public class ShowDescriptionAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;

    @Override
    public void execute() throws IOException {
        Book book = input.choose("Описание какой книги получить?", shop.getBooks(SortBook.NONE));
        if(book == null) return;

        System.out.println(shop.getBookDescription(book));
    }
}
