package persistence;

import config.ShopConfig;
import model.*;
import reflection.di.Inject;

import java.io.IOException;

public class SerializeShop {
    @Inject
    private ShopStateStore store;
    @Inject
    private BookOperations books;
    @Inject
    private OrderOperations orders;
    @Inject
    private RequestOperations requests;
    @Inject
    private ShopConfig config;

    public void serialize() throws IOException {
        ShopState state = new ShopState(
                books.getBooks(SortBook.NONE),
                orders.getOrders(SortOrder.NONE),
                requests.getRequests(),
                config.isAutoCloseRequests()
        );
        store.save(state);
    }
}
