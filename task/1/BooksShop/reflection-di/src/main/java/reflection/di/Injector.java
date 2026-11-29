package reflection.di;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Injector {
    private final Map<Class<?>, Class<?>> bindings = new HashMap<>();
    private final Map<Class<?>, Object> instances = new HashMap<>();
    private final Map<Class<?>, Object> singletons = new HashMap<>();

    public <T> void bind(Class<T> type, Class<? extends T> implementation) {
        addBinding(type);
        Objects.requireNonNull(implementation);
        if (!type.isAssignableFrom(implementation) || implementation.isInterface()
                || Modifier.isAbstract(implementation.getModifiers())) {
            throw new IllegalArgumentException("Некорректная реализация " + implementation.getName());
        }
        bindings.put(type, implementation);
    }

    public <T> void bindInstance(Class<T> type, T instance) {
        addBinding(type);
        instances.put(type, type.cast(Objects.requireNonNull(instance)));
    }

    public <T> T create(Class<T> type) {
        return type.cast(resolve(type, new LinkedHashSet<>()));
    }

    public void inject(Object target) {
        Objects.requireNonNull(target);
        Set<Class<?>> path = new LinkedHashSet<>();
        path.add(target.getClass());
        injectFields(target, path);
    }

    private void addBinding(Class<?> type) {
        Objects.requireNonNull(type);
        if (bindings.containsKey(type) || instances.containsKey(type) || singletons.containsKey(type)) {
            throw new IllegalArgumentException("Тип уже связан: " + type.getName());
        }
    }

    private Object resolve(Class<?> type, Set<Class<?>> path) {
        if (instances.containsKey(type)) return instances.get(type);
        Class<?> implementation = bindings.getOrDefault(type, type);
        if (instances.containsKey(implementation)) return instances.get(implementation);
        if (singletons.containsKey(implementation)) return singletons.get(implementation);

        if (implementation.isInterface() || Modifier.isAbstract(implementation.getModifiers())) {
            throw new IllegalStateException("Не задана реализация для " + type.getName());
        }
        if (!path.add(implementation)) {
            throw new IllegalStateException("Циклическая зависимость: " + path + " -> " + implementation.getName());
        }
        try {
            Object instance = instantiate(implementation);
            injectFields(instance, path);
            if (implementation.isAnnotationPresent(Singleton.class)) {
                singletons.put(implementation, instance);
            }
            return instance;
        } finally {
            path.remove(implementation);
        }
    }

    private static Object instantiate(Class<?> type) {
        try {
            Constructor<?> constructor = type.getDeclaredConstructor();
            if (!constructor.trySetAccessible()) {
                throw new IllegalStateException("Конструктор недоступен: " + type.getName());
            }
            return constructor.newInstance();
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Ошибка конструктора " + type.getName(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Не удалось создать " + type.getName(), e);
        }
    }

    private void injectFields(Object target, Set<Class<?>> path) {
        for (Class<?> type = target.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Inject.class)) continue;
                if (Modifier.isFinal(field.getModifiers()) || Modifier.isStatic(field.getModifiers())
                        || field.getType().isPrimitive() || !field.trySetAccessible()) {
                    throw new IllegalArgumentException("Невозможно внедрить зависимость в " + field);
                }
                try {
                    field.set(target, resolve(field.getType(), path));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Невозможно записать поле " + field, e);
                }
            }
        }
    }
}
