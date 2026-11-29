package model;

import java.time.LocalDate;
import java.util.List;

public interface OrderOperations {
    Order createOrder(Book book, User customer);
    void cancelOrder(Order order);
    void changeOrderStatus(Order order, OrderStatus status);
    void importOrders(List<Order> orders);
    List<Order> getOrders(SortOrder sort);
    List<Order> getCompletedOrders(LocalDate from, LocalDate to, SortOrder sort);
    float getEarnedAmount(LocalDate start, LocalDate end);
    int getTotalOrders(LocalDate start, LocalDate end);
}
