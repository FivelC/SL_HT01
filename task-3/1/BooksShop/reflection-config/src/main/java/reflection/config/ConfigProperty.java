package reflection.config;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Изменяемое поле объекта загружается из properties. Ключ по умолчанию: ИмяКласса.имяПоля.
 * Значения одномерного массива или коллекции перечисляются через запятую.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConfigProperty {
    String configFileName() default "config.properties";
    String propertyName() default "";
    PropertyType type() default PropertyType.AUTO;
}
