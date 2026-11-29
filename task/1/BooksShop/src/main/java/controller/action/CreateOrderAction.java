package controller.action;

import reflection.di.Inject;
import model.*;
import controller.Input;
import view.IAction;
import view.OrderView;

import java.io.IOException;

public class CreateOrderAction implements IAction {
    @Inject
    private Input input;
    @Inject
    private BookOperations books;
    @Inject
    private OrderOperations orders;
    @Inject
    private OrderView orderView;

    @Override
    public void execute() throws IOException {
        Book book = input.choose("Какую книгу хотите получить?", books.getBooks(SortBook.NONE));
        if (book == null) {
            return;
        }
            try {
                String firstName = input.readLine("Ваше имя \n");
                String lastName = input.readLine("Ваша фамилия \n");
                Order order = orders.createOrder(book,new User(firstName,lastName));
                System.out.println("Заказ создан: \n" + orderView.format(order));

                if(order.isWaitingForBook()) System.out.println("Книги нет в наличии — создан запрос");

            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }
