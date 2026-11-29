package persistence;

import java.io.IOException;
import java.util.Optional;

public interface ShopStateStore {
    Optional<ShopState> load() throws IOException;
    void save(ShopState state) throws IOException;
}
