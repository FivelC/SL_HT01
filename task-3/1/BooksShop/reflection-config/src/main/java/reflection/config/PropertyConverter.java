package reflection.config;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

class PropertyConverter {
    private final Map<Class<?>, Function<String, ?>> converters = new HashMap<>();

    PropertyConverter() {
        register(String.class, value -> value);
        register(Byte.class, Byte::valueOf);
        register(Short.class, Short::valueOf);
        register(Integer.class, Integer::valueOf);
        register(Long.class, Long::valueOf);
        register(Float.class, Float::valueOf);
        register(Double.class, Double::valueOf);
        register(Boolean.class, PropertyConverter::parseBoolean);
        register(Character.class, PropertyConverter::parseChar);
        register(BigDecimal.class, BigDecimal::new);
        register(BigInteger.class, BigInteger::new);
        register(Path.class, Path::of);
        register(LocalDate.class, LocalDate::parse);
    }

    <T> void register(Class<T> type, Function<String, ? extends T> converter) {
        converters.put(Objects.requireNonNull(type), Objects.requireNonNull(converter));
    }

    Object convert(String value, FieldType field, PropertyType type) {
        Class<?> fieldType = field.rawClass();
        if (type == PropertyType.AUTO && converters.containsKey(boxed(fieldType))) {
            return convertValue(value, fieldType, type);
        }
        if (fieldType.isArray()) {
            Class<?> elementType = fieldType.getComponentType();
            String[] parts = split(value);
            Object array = Array.newInstance(elementType, parts.length);
            for (int i = 0; i < parts.length; i++) {
                Array.set(array, i, convertValue(parts[i].trim(), elementType, type));
            }
            return array;
        }
        if (Collection.class.isAssignableFrom(fieldType)) {
            Class<?> elementType = field.collectionElement();
            Collection<Object> collection = createCollection(fieldType, elementType);
            for (String part : split(value)) {
                collection.add(convertValue(part.trim(), elementType, type));
            }
            return collection;
        }
        return convertValue(value, fieldType, type);
    }

    private Object convertValue(String value, Class<?> target, PropertyType type) {
        Class<?> boxedTarget = boxed(target);
        Class<?> valueType = type.resolve(boxedTarget);
        if (type == PropertyType.AUTO && !converters.containsKey(valueType)
                && !valueType.isEnum() && valueType.isAssignableFrom(String.class)) {
            valueType = String.class;
        }

        if (!boxedTarget.isAssignableFrom(valueType)) {
            throw new IllegalArgumentException(valueType.getSimpleName() + " несовместим с " + target.getSimpleName());
        }
        if (valueType.isEnum()) return parseEnum(valueType, value.trim());
        Function<String, ?> converter = converters.get(valueType);
        if (converter == null) {
            throw new IllegalArgumentException("Нет преобразователя для " + valueType.getTypeName());
        }
        return converter.apply(valueType == String.class || valueType == Character.class ? value : value.trim());
    }

    private static String[] split(String value) {
        return value.isBlank() ? new String[0] : value.split(",", -1);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Collection<Object> createCollection(Class<?> type, Class<?> elementType) {
        if (type == EnumSet.class && elementType.isEnum()) return EnumSet.noneOf((Class) elementType);
        if (type.isAssignableFrom(ArrayList.class)) return new ArrayList<>();
        if (type.isAssignableFrom(LinkedHashSet.class)) return new LinkedHashSet<>();
        if (type.isAssignableFrom(ArrayDeque.class)) return new ArrayDeque<>();
        if (type.isAssignableFrom(TreeSet.class)) return new TreeSet<>();
        try {
            var constructor = type.getDeclaredConstructor();
            if (!constructor.trySetAccessible()) {
                throw new IllegalArgumentException("Конструктор недоступен: " + type.getTypeName());
            }
            return (Collection<Object>) constructor.newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Невозможно создать коллекцию " + type.getTypeName(), e);
        }
    }

    private static Class<?> boxed(Class<?> type) {
        if (type == boolean.class) return Boolean.class;
        if (type == byte.class) return Byte.class;
        if (type == short.class) return Short.class;
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == float.class) return Float.class;
        if (type == double.class) return Double.class;
        if (type == char.class) return Character.class;
        return type;
    }

    private static boolean parseBoolean(String value) {
        if (value.equalsIgnoreCase("true")) return true;
        if (value.equalsIgnoreCase("false")) return false;
        throw new IllegalArgumentException("Ожидается true или false");
    }

    private static char parseChar(String value) {
        if (value.length() == 1) return value.charAt(0);
        throw new IllegalArgumentException("Ожидается один символ");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parseEnum(Class<?> type, String value) {
        return Enum.valueOf((Class) type, value);
    }
}
