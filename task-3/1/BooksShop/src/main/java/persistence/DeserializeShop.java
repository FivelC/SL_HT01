package persistence;

import model.BookOperations;
import model.OrderOperations;
import model.RequestOperations;
import reflection.di.Inject;

import java.io.IOException;

public class DeserializeShop {
    @Inject
    private ShopStateStore store;
    @Inject
    private BookOperations books;
    @Inject
    private OrderOperations orders;
    @Inject
    private RequestOperations requests;

    public void restore() throws IOException {
        store.load().ifPresent(state -> {
            books.importBooks(state.books());
            requests.importRequests(state.requests());
            orders.importOrders(state.orders());
        });
    }
}
