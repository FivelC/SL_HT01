package reflection.config;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Function;

public class Configurator {
    private final Path directory;
    private final PropertyConverter converter = new PropertyConverter();

    public Configurator() {
        this(Path.of("."));
    }

    public Configurator(Path directory) {
        this.directory = Objects.requireNonNull(directory);
    }

    public <T> void registerConverter(Class<T> type, Function<String, ? extends T> convert) {
        converter.register(type, convert);
    }

    public void configure(Object target) {
        configure(target, error -> { throw new IllegalArgumentException(error); });
    }

    public void configure(Object target, Consumer<String> onError) {
        Objects.requireNonNull(target);
        Objects.requireNonNull(onError);
        Map<Path, Properties> files = new HashMap<>();
        for (Class<?> type = target.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                ConfigProperty property = field.getAnnotation(ConfigProperty.class);
                if (property == null) continue;
                checkField(field);

                Path path = directory.resolve(property.configFileName()).normalize();
                Properties values = files.computeIfAbsent(path, file -> load(file, onError));
                String key = property.propertyName().isEmpty()
                        ? type.getSimpleName() + "." + field.getName()
                        : property.propertyName();
                String value = values.getProperty(key);
                if (value != null) setValue(target, field, property, path, key, value, onError);
            }
        }
    }

    private static void checkField(Field field) {
        if (Modifier.isFinal(field.getModifiers()) || Modifier.isStatic(field.getModifiers())
                || !field.trySetAccessible()) {
            throw new IllegalArgumentException("Невозможно настроить поле " + field);
        }
    }

    private static Properties load(Path file, Consumer<String> onError) {
        Properties values = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            values.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            onError.accept("Не удалось прочитать " + file + ": " + e.getMessage());
            values.clear();
        }
        return values;
    }

    private void setValue(Object target, Field field, ConfigProperty property, Path file,
                          String key, String value, Consumer<String> onError) {
        Object result;
        try {
            result = converter.convert(value, new FieldType(field, target.getClass()), property.type());
        } catch (RuntimeException e) {
            onError.accept("Неверное значение " + key + " в " + file + ": " + e.getMessage());
            return;
        }
        try {
            field.set(target, result);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Невозможно записать поле " + field, e);
        }
    }
}
