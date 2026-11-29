package reflection.config;

public enum PropertyType {
    AUTO(null),
    STRING(String.class),
    BOOLEAN(Boolean.class),
    BYTE(Byte.class),
    SHORT(Short.class),
    INT(Integer.class),
    LONG(Long.class),
    FLOAT(Float.class),
    DOUBLE(Double.class),
    CHAR(Character.class);

    private final Class<?> valueClass;

    PropertyType(Class<?> valueClass) {
        this.valueClass = valueClass;
    }

    Class<?> resolve(Class<?> fieldType) {
        return this == AUTO ? fieldType : valueClass;
    }
}
