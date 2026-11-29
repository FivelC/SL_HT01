package reflection.config;

import junit.framework.TestCase;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ConfiguratorTest extends TestCase {
    private enum Mode { SIMPLE, FULL }
    private record Label(String text) {}

    private static class BaseSettings {
        @ConfigProperty
        private int limit;
    }

    private static class Settings extends BaseSettings {
        @ConfigProperty
        private int[] ports;
        @ConfigProperty
        private Object title;
        @ConfigProperty
        private LocalDate start;
        @ConfigProperty
        private Set<Mode> modes;
        @ConfigProperty
        private Label label;
        @ConfigProperty(configFileName = "extra.properties", propertyName = "numbers", type = PropertyType.LONG)
        private List<Number> numbers;
        @ConfigProperty
        private boolean enabled = true;
        @ConfigProperty
        private String missing = "default";
    }

    public void testConfiguresPrivateFieldsAndKeepsDefaults() throws Exception {
        Path folder = Files.createTempDirectory("config-test-");
        Path primary = folder.resolve("config.properties");
        Path extra = folder.resolve("extra.properties");
        try {
            Files.writeString(primary, """
                    BaseSettings.limit=7
                    Settings.ports=80, 443
                    Settings.title=Книжный магазин
                    Settings.start=2025-01-10
                    Settings.modes=SIMPLE,FULL,SIMPLE
                    Settings.label=книги
                    Settings.enabled=invalid
                    """);
            Files.writeString(extra, "numbers=5,10");
            Settings settings = new Settings();
            Configurator configurator = new Configurator(folder);
            configurator.registerConverter(Label.class, Label::new);

            List<String> errors = new ArrayList<>();
            configurator.configure(settings, errors::add);

            assertEquals(7, ((BaseSettings) settings).limit);
            assertTrue(java.util.Arrays.equals(new int[]{80, 443}, settings.ports));
            assertEquals("Книжный магазин", settings.title);
            assertEquals(LocalDate.of(2025, 1, 10), settings.start);
            assertEquals(Set.of(Mode.SIMPLE, Mode.FULL), settings.modes);
            assertEquals(new Label("книги"), settings.label);
            assertEquals(List.of(5L, 10L), settings.numbers);
            assertEquals("default", settings.missing);
            assertTrue(settings.enabled);
            assertEquals(1, errors.size());
            assertTrue(errors.getFirst().contains("Settings.enabled"));
        } finally {
            Files.deleteIfExists(extra);
            Files.deleteIfExists(primary);
            Files.deleteIfExists(folder);
        }
    }

    private static class GenericSettings<T> {
        @ConfigProperty
        private List<T> codes;
        @ConfigProperty
        private T[] ports;
    }

    private static class IntegerList extends ArrayList<Integer> {}

    private static class IntegerSettings extends GenericSettings<Integer> {
        @ConfigProperty
        private IntegerList levels;
    }

    public void testResolvesTypesThroughInheritance() throws Exception {
        Path folder = Files.createTempDirectory("config-types-");
        Path file = folder.resolve("config.properties");
        try {
            Files.writeString(file, """
                    GenericSettings.codes=4,5
                    GenericSettings.ports=80,443
                    IntegerSettings.levels=1,2
                    """);
            IntegerSettings settings = new IntegerSettings();
            new Configurator(folder).configure(settings);

            GenericSettings<Integer> generic = settings;
            assertEquals(List.of(4, 5), generic.codes);
            assertEquals(List.of(80, 443), List.of(generic.ports));
            assertEquals(List.of(1, 2), settings.levels);
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(folder);
        }
    }
}
