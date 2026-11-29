package persistence;

import reflection.di.Inject;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class JsonShopStateStore implements ShopStateStore {
    private final Path file = Path.of("app_state.json");

    @Inject
    private ObjectMapper mapper;

    @Override
    public Optional<ShopState> load() throws IOException {
        if (Files.notExists(file)) return Optional.empty();
        return Optional.of(mapper.readValue(file.toFile(), ShopState.class));
    }

    @Override
    public void save(ShopState state) throws IOException {
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(state);
        Files.writeString(file, json);
    }
}
