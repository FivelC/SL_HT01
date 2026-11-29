package reflection.config;

import java.lang.reflect.Field;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

class FieldType {
    private final Type type;
    private final Map<TypeVariable<?>, Type> arguments;

    FieldType(Field field, Class<?> targetClass) {
        type = field.getGenericType();
        arguments = findArguments(targetClass, field.getDeclaringClass(), Map.of());
    }

    Class<?> rawClass() {
        return rawClass(type, arguments);
    }

    Class<?> collectionElement() {
        Map<TypeVariable<?>, Type> collectionArguments = findArguments(type, Collection.class, arguments);
        return rawClass(Collection.class.getTypeParameters()[0], collectionArguments);
    }

    private static Map<TypeVariable<?>, Type> findArguments(
            Type type, Class<?> target, Map<TypeVariable<?>, Type> inherited) {
        Type resolved = resolve(type, inherited);
        Class<?> current = rawClass(resolved, inherited);
        Map<TypeVariable<?>, Type> arguments = new HashMap<>(inherited);

        if (resolved instanceof ParameterizedType parameterized) {
            TypeVariable<?>[] variables = current.getTypeParameters();
            Type[] values = parameterized.getActualTypeArguments();
            for (int i = 0; i < variables.length; i++) {
                arguments.put(variables[i], resolve(values[i], inherited));
            }
        }

        if (current == target) return arguments;
        Type parent = current.getGenericSuperclass();
        if (parent != null && target.isAssignableFrom(rawClass(parent, arguments))) {
            return findArguments(parent, target, arguments);
        }
        for (Type contract : current.getGenericInterfaces()) {
            if (target.isAssignableFrom(rawClass(contract, arguments))) {
                return findArguments(contract, target, arguments);
            }
        }
        throw new IllegalArgumentException(target.getName() + " не является родительским типом " + current.getName());
    }

    private static Class<?> rawClass(Type type, Map<TypeVariable<?>, Type> arguments) {
        Type resolved = resolve(type, arguments);
        if (resolved instanceof Class<?> cls) return cls;
        if (resolved instanceof ParameterizedType parameterized) return (Class<?>) parameterized.getRawType();
        if (resolved instanceof GenericArrayType array) {
            return rawClass(array.getGenericComponentType(), arguments).arrayType();
        }
        throw new IllegalArgumentException("Неизвестный тип " + resolved.getTypeName());
    }

    private static Type resolve(Type type, Map<TypeVariable<?>, Type> arguments) {
        if (type instanceof TypeVariable<?> variable) {
            return resolve(arguments.getOrDefault(variable, variable.getBounds()[0]), arguments);
        }
        if (type instanceof WildcardType wildcard) {
            Type[] lower = wildcard.getLowerBounds();
            return resolve(lower.length == 0 ? wildcard.getUpperBounds()[0] : lower[0], arguments);
        }
        return type;
    }
}
