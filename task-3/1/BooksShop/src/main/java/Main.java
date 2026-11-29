import config.ShopConfig;
import controller.ConsoleInput;
import controller.Input;
import controller.MenuController;
import model.BookOperations;
import model.OrderOperations;
import model.RequestOperations;
import model.Shop;
import persistence.DeserializeShop;
import persistence.JsonShopStateStore;
import persistence.ShopStateStore;
import reflection.config.Configurator;
import reflection.di.Injector;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

class Main {
    public static void main(String[] args) throws IOException {
        ShopConfig config = new ShopConfig();
        new Configurator().configure(config, System.out::println);

        Injector injector = new Injector();
        injector.bindInstance(ShopConfig.class, config);
        injector.bindInstance(ObjectMapper.class, new ObjectMapper());
        injector.bind(Input.class, ConsoleInput.class);
        injector.bind(BookOperations.class, Shop.class);
        injector.bind(OrderOperations.class, Shop.class);
        injector.bind(RequestOperations.class, Shop.class);
        injector.bind(ShopStateStore.class, JsonShopStateStore.class);

        injector.create(DeserializeShop.class).restore();
        injector.create(MenuController.class).run();
    }
}
