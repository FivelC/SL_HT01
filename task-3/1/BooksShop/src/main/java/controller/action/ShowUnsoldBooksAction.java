package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;

import java.io.IOException;
import java.util.List;

public class ShowUnsoldBooksAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations shop;

    @Override
    public void execute() throws IOException {
        SortUnsoldBook sort = input.choose("В каком порядке выдать?", List.of(SortUnsoldBook.values()));
        shop.getUnsoldBooks(sort).forEach(System.out::println);
    }
}
