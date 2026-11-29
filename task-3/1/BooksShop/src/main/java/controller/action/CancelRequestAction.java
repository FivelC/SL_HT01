package controller.action;

import config.ShopConfig;
import controller.Input;
import model.BookOperations;
import model.RequestOperations;
import reflection.di.Inject;
import model.Book;
import model.BookRequest;
import model.SortBook;
import view.IAction;

import java.io.IOException;

public class CancelRequestAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private RequestOperations shop;
    @Inject
    private BookOperations books;
    @Inject
    private ShopConfig config;

    @Override
    public void execute() throws IOException {
        if(config.isAutoCloseRequests()){
            Book find = input.choose("Запросы на какую книгу закрыть?", books.getBooks(SortBook.NONE));
            if (find == null) return;
            shop.closeRequests(find);
        } else {
            BookRequest request = input.choose("Какой закрыть запрос?",shop.getRequests().stream()
                                                                            .filter(BookRequest::isOpen).toList());
            if (request == null) return;
            try {
                shop.closeRequest(request);
            } catch (Exception e){
                System.out.println("Не получилось закрыть реквест: " + request.getId() + ". ошибка: " + e.getMessage());
            }

        }
    }
}
