package model;

import config.ShopConfig;

import reflection.di.Inject;
import reflection.di.Singleton;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Singleton
public class Shop implements BookOperations, OrderOperations, RequestOperations {
    @Inject
    private ShopConfig config;
    @Inject
    private Storage storage;
    @Inject
    private OrderProcessor orderProcessor;
    @Inject
    private RequestProcessor requestProcessor;
    @Override
    public void removeBook(Book book){
        storage.removeBook(book);
    }

    @Override
    public void storeBook(Book book){
        storeBook(book, LocalDate.now());
    }

    @Override
    public void importBooks(List<Book> books){
        for(Book book : books){
            storage.importBook(book);
        }
    }

    @Override
    public Book findBookById(int id){
        return storage.findById(id);
    }

    @Override
    public BookRequest findRequestById(int id){
        return requestProcessor.findById(id);
    }

    @Override
    public void importOrders(List<Order> orders){
        for (Order order : orders){
            orderProcessor.importOrder(order);
        }
    }

    @Override
    public void importRequests(List<BookRequest> requests){
        for (BookRequest request : requests){
            requestProcessor.importRequest(request);
        }
    }

    public void storeBook(Book book, LocalDate arrivalDate){
        storage.storeBook(book, arrivalDate);
        if(config.isAutoCloseRequests()) requestProcessor.closeRequests(book);

    }

//    public BookRequest createRequest(Book book, User customer){
//        if (storage.isAvailable(book)) throw new IllegalStateException(book.getName() + " есть в наличии");
//        return requestProcessor.createRequest(book, customer);
//    }
    @Override
    public Order createOrder(Book book, User customer){
        BookRequest request = storage.isAvailable(book) ? null : requestProcessor.createRequest(book, customer);
        return orderProcessor.createOrder(book, request, customer);
    }

    @Override
    public void cancelOrder(Order order){
        orderProcessor.cancelOrder(order);
    }

    @Override
    public void closeRequest(BookRequest request){
        if (!storage.isAvailable(request.getBook()))
            throw new IllegalStateException("Нельзя закрыть запрос: книги «" + request.getBook().getName() + "» нет на складе");
        requestProcessor.closeRequest(request);
    }

    @Override
    public void closeRequests(Book book){
        requestProcessor.closeRequests(book);
    }

    @Override
    public void changeOrderStatus(Order order, OrderStatus status){
        orderProcessor.changeStatus(order, status);
    }

//    public void completeOrder(Order order, LocalDate date){
//        orderProcessor.changeStatus(order, OrderStatus.COMPLETED, date);
//    }

    @Override
    public List<Book> getBooks(SortBook status) {
        return storage.getBooks(status);
    }

    @Override
    public String getBookDescription(Book book){
        return storage.getDescription(book);
    }

    @Override
    public List<Book> getUnsoldBooks(SortUnsoldBook sort){
        return getUnsoldBooks(sort, LocalDate.now());
    }

    public List<Book> getUnsoldBooks(SortUnsoldBook sort, LocalDate today){
        LocalDate border = today.minusMonths(config.getUnsoldMonths());
        List<Book> res = new ArrayList<>();
        for (Book book : storage.getBooks(SortBook.NONE)){
            if (book.getStatus() != BookStatus.AVAILABLE) continue;
            if (book.getArrivalDate().isAfter(border)) continue;
            LocalDate lastSale = orderProcessor.getLastSaleDate(book);
            if (lastSale == null || lastSale.isBefore(border)) res.add(book);
        }
        Comparator<Book> comparator = switch (sort){
            case SortUnsoldBook.DATE -> Comparator.comparing(Book::getArrivalDate);
            case SortUnsoldBook.COST -> Comparator.comparing(Book::getCost);
        };
        res.sort(comparator);
        return res;
    }

    @Override
    public List<Order> getOrders(SortOrder status) {
        return orderProcessor.getOrders(status);
    }

    @Override
    public List<Order> getCompletedOrders(LocalDate from, LocalDate to, SortOrder sort) {
        return orderProcessor.getCompletedOrders(from, to, sort);
    }
    @Override
    public float getEarnedAmount(LocalDate start, LocalDate end){
        List<Order> compl = orderProcessor.getCompletedOrders(start, end, SortOrder.NONE);
        float res = (float)compl.stream().mapToDouble(Order::getCost).sum();
        return res;
    }
    @Override
    public int getTotalOrders(LocalDate start, LocalDate end){
        List<Order> compl = orderProcessor.getCompletedOrders(start,end, SortOrder.NONE);
        return compl.size();
    }


    @Override
    public List<BookRequest> getRequests() {
        return requestProcessor.getRequests();
    }

    public boolean isAutoCloseRequests() {
        return config.isAutoCloseRequests();
    }


    @Override
    public List<RequestInfo> getRequests(SortRequest sort) {
        return requestProcessor.getRequests(sort);
    }

}
