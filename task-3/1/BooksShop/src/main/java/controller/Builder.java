package controller;

import controller.action.*;
import controller.factory.BookActionFactory;
import reflection.di.Inject;
import controller.factory.OrderActionFactory;
import controller.factory.RequestActionFactory;
import view.Menu;
import view.MenuItem;

import java.util.List;

public class Builder {
    @Inject
    private BookActionFactory books;
    @Inject
    private OrderActionFactory orders;
    @Inject
    private RequestActionFactory requests;
    @Inject
    private ShowDescriptionAction showDescriptionAction;
    @Inject
    private ShowUnsoldBooksAction showUnsoldBooksAction;
    @Inject
    private CompleteOrderAction completeOrderAction;
    @Inject
    private ShowOrderInfoAction showOrderInfoAction;
    @Inject
    private ShowCompletedOrdersAction showCompletedOrdersAction;
    @Inject
    private ShowEarnedAction showEarnedAction;
    @Inject
    private ShowTotalOrdersAction showTotalOrdersAction;
    @Inject
    private SerializeAction serializeAction;

    private Menu rootMenu;

    public Menu getRootMenu() {
        return rootMenu;
    }

    public void buildMenu() {
        rootMenu = new Menu();
        rootMenu.setName("Главное меню");

        Menu booksMenu = new Menu();
        booksMenu.setName("Книги");

        Menu ordersMenu = new Menu();
        ordersMenu.setName("Заказы");

        Menu requestsMenu = new Menu();
        requestsMenu.setName("Запросы");

        Menu CsvMenu = new Menu();
        CsvMenu.setName("Экспорт/Импорт");

        rootMenu.setMenuItems(List.of(
                new MenuItem("Книги", null, booksMenu),
                new MenuItem("Заказы", null, ordersMenu),
                new MenuItem("Запросы", null, requestsMenu),
                new MenuItem("Экспорт/Импорт", null, CsvMenu),
                new MenuItem("Выход", () -> System.exit(0), null)
        ));

        booksMenu.setMenuItems(List.of(
                new MenuItem("Показать книги", books.createShowAction(), booksMenu),
                new MenuItem("Поступление книги на склад", books.createAddAction(), booksMenu),
                new MenuItem("Списать книгу", books.createRemoveAction(), booksMenu),
                new MenuItem("Описание книги", showDescriptionAction, booksMenu),
                new MenuItem("Залежавшиеся книги", showUnsoldBooksAction, booksMenu),
                new MenuItem("Назад", null, rootMenu)
        ));

        ordersMenu.setMenuItems(List.of(
                new MenuItem("Показать заказы", orders.createShowAction(), ordersMenu),
                new MenuItem("Создать заказ", orders.createAddAction(), ordersMenu),
                new MenuItem("Выполнить заказ", completeOrderAction, ordersMenu),
                new MenuItem("Отменить заказ", orders.createRemoveAction(), ordersMenu),
                new MenuItem("Детали заказа", showOrderInfoAction, ordersMenu),
                new MenuItem("Выполненные заказы за период", showCompletedOrdersAction, ordersMenu),
                new MenuItem("Доход за период", showEarnedAction, ordersMenu),
                new MenuItem("Количество выполненных заказов за период", showTotalOrdersAction, ordersMenu),
                new MenuItem("Назад", null, rootMenu)
        ));

        requestsMenu.setMenuItems(List.of(
                new MenuItem("Показать запросы", requests.createShowAction(), requestsMenu),
                new MenuItem("Закрыть запрос", requests.createRemoveAction(), requestsMenu),
                new MenuItem("Назад", null, rootMenu)
        ));

        CsvMenu.setMenuItems(List.of(
                new MenuItem("Экспорт Книг", books.exportAction(), CsvMenu),
                new MenuItem("Экспорт Заказов", orders.exportAction(), CsvMenu),
                new MenuItem("Экспорт Запросов", requests.exportAction(), CsvMenu),
                new MenuItem("Экспорт Магазина(JSON)", serializeAction,CsvMenu),
                new MenuItem("Импорт Книг", books.importAction(), CsvMenu),
                new MenuItem("Импорт Запросов", requests.importAction(), CsvMenu),
                new MenuItem("Импорт Заказов", orders.importAction(), CsvMenu),
                new MenuItem("Назад", null, rootMenu)
        ));
    }
}
